import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;

/**
 * Generates song recommendations from user-selected songs.
 *
 * This class builds the rating matrix, applies predictions when possible,
 * fills missing values, normalizes the data, clusters songs with K-means,
 * and writes recommendation pairs to the output file.
 *
 * @author Shawn Ellinwood
 */

public class RecommendationEngine {

    private static final String NO_RECOMMENDATIONS_MESSAGE = "no songs to recommend. Songs may have been removed. "
            + "Try with a larger file or fewer selections.";

    /**
     * Runs the recommendation engine using command-line arguments.
     *
     * @param args the command-line arguments containing the input file,
     *             output file, recommendation mode, and selected songs
     * @throws Exception if recommendation generation cannot be completed
     */

    public static void run(String[] args) throws Exception {

        validateArguments(args);

        String inputFile = args[0];
        String outputFile = args[1];

        List<String> selectedSongs = extractSelectedSongs(args);

        Map<String, Map<String, Integer>> originalMatrix = RatingMatrixBuilder.build(inputFile);

        Map<String, Map<String, Integer>> matrix = copyMatrix(originalMatrix);

        List<String> predictions = buildPredictionsSafe(inputFile);

        PredictionMerger.apply(matrix, predictions);
        MissingValueFiller.fill(matrix, inputFile);

        validateSelectedSongs(selectedSongs, originalMatrix);

        int viableSongs = countViableSongs(inputFile);

        if (viableSongs <= selectedSongs.size()) {
            throw new IllegalArgumentException(NO_RECOMMENDATIONS_MESSAGE);
        }

        Map<String, Map<String, Double>> normalized = SongNormalizer.normalize(matrix);

        if (normalized.size() < 2) {
            throw new IllegalArgumentException(NO_RECOMMENDATIONS_MESSAGE);
        }

        Map<String, List<String>> clusters = KMeansClustering.cluster(normalized, selectedSongs);

        List<RecommendationRow> rows = buildRecommendationRows(clusters, selectedSongs);

        if (rows.isEmpty()) {
            throw new IllegalArgumentException(NO_RECOMMENDATIONS_MESSAGE);
        }

        sortRecommendationRows(rows);

        List<String> output = buildOutput(rows);

        CsvIO.writeLines(outputFile, output);
    }

    private static Map<String, Map<String, Integer>> copyMatrix(
            Map<String, Map<String, Integer>> originalMatrix) {

        Map<String, Map<String, Integer>> matrix = new HashMap<>();

        for (String song : originalMatrix.keySet()) {
            matrix.put(song, new HashMap<>(originalMatrix.get(song)));
        }

        return matrix;
    }

    private static void validateSelectedSongs(
            List<String> selectedSongs,
            Map<String, Map<String, Integer>> originalMatrix) {

        for (String song : selectedSongs) {
            if (!originalMatrix.containsKey(song)) {
                throw new IllegalArgumentException(
                        "selected songs must have more than one distinct rating");
            }
        }
    }

    private static List<RecommendationRow> buildRecommendationRows(
            Map<String, List<String>> clusters,
            List<String> selectedSongs) {

        List<RecommendationRow> rows = new ArrayList<>();

        for (String seedSong : selectedSongs) {

            List<String> clusterSongs = clusters.get(seedSong);

            if (clusterSongs == null || clusterSongs.isEmpty()) {
                continue;
            }

            for (String song : clusterSongs) {
                if (!selectedSongs.contains(song)) {
                    rows.add(new RecommendationRow(seedSong, song));
                }
            }
        }

        return rows;
    }

    private static int countViableSongs(String filename) {

        Map<String, HashSet<Integer>> distinctRatingsBySong = new HashMap<>();

        for (CSVRecord record : CsvIO.readRecords(filename)) {
            String song = record.get(0).trim();
            int rating = Integer.parseInt(record.get(2).trim());

            distinctRatingsBySong
                    .computeIfAbsent(song, unused -> new HashSet<>())
                    .add(rating);
        }

        int viableSongCount = 0;

        for (HashSet<Integer> ratings : distinctRatingsBySong.values()) {
            if (ratings.size() > 1) {
                viableSongCount++;
            }
        }

        return viableSongCount;
    }

    private static void validateArguments(String[] args) {
        if (args.length < 4) {
            throw new IllegalArgumentException(
                    "must select at least one song for recommendations");
        }
    }

    private static List<String> extractSelectedSongs(String[] args) {

        List<String> selectedSongs = new ArrayList<>();

        for (int argumentIndex = 3; argumentIndex < args.length; argumentIndex++) {
            selectedSongs.add(args[argumentIndex]);
        }

        HashSet<String> uniqueSongs = new HashSet<>(selectedSongs);

        if (uniqueSongs.size() != selectedSongs.size()) {
            throw new IllegalArgumentException("duplicate song selection");
        }

        return selectedSongs;
    }

    private static List<String> buildPredictionsSafe(String inputFile) {

        try {
            return UserPredictionCalculator.buildPredictions(inputFile);
        } catch (IllegalArgumentException e) {

            if ("no predictions to be made".equals(e.getMessage())) {
                List<String> empty = new ArrayList<>();
                empty.add("song,user,predicted rating");
                return empty;
            }

            throw new IllegalArgumentException(NO_RECOMMENDATIONS_MESSAGE);
        }
    }

    private static void sortRecommendationRows(
            List<RecommendationRow> rows) {

        rows.sort((firstRow, secondRow) -> {
            int comparison = firstRow.userChoice.compareTo(secondRow.userChoice);

            if (comparison != 0) {
                return comparison;
            }

            return firstRow.recommendation.compareTo(
                    secondRow.recommendation);
        });
    }

    private static List<String> buildOutput(
            List<RecommendationRow> rows) {

        List<String> output = new ArrayList<>();

        output.add("user choice,recommendation");

        for (RecommendationRow row : rows) {
            output.add(formatRecommendationRow(row));
        }

        return output;
    }

    private static String formatRecommendationRow(
            RecommendationRow row) {

        StringBuilder builder = new StringBuilder();

        try (CSVPrinter printer = new CSVPrinter(
                builder,
                CSVFormat.DEFAULT)) {

            printer.printRecord(row.userChoice, row.recommendation);
        } catch (IOException e) {
            throw new IllegalArgumentException("Error writing file");
        }

        return builder.toString().trim();
    }

    private static class RecommendationRow {

        private final String userChoice;
        private final String recommendation;

        RecommendationRow(
                String userChoice,
                String recommendation) {

            this.userChoice = userChoice;
            this.recommendation = recommendation;
        }
    }
}