import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * Generates a playlist of recommended songs using clustered rating data.
 *
 * The generator builds a song-user rating matrix, fills missing values,
 * normalizes the data, clusters songs with K-means, and outputs up to
 * twenty recommended songs based on the user's selected songs.
 *
 * @author Shawn Ellinwood
 */

public class PlaylistGenerator {

    /**
     * Runs playlist generation using command-line arguments.
     *
     * @param args the command-line arguments containing the input file,
     *             output file, playlist mode, number of centroids, and
     *             selected songs
     * @throws IllegalArgumentException if the arguments are invalid, if a
     *                                  selected song is missing, or if no
     *                                  songs can be recommended
     */

    public static void run(String[] args) {

        validateArguments(args);

        String inputFile = args[0];
        String outputFile = args[1];

        List<String> userSelectedSongs = extractUserSongs(args);
        int numberOfCentroids = Integer.parseInt(args[3]);

        Map<String, Map<String, Integer>> ratingMatrix = RatingMatrixBuilder.build(inputFile);

        applyPredictionsIfPossible(inputFile, ratingMatrix);

        Map<String, Map<String, Double>> normalizedData = SongNormalizer.normalize(ratingMatrix);

        validateSelections(userSelectedSongs, normalizedData);

        Map<String, List<String>> clusters = buildClusters(userSelectedSongs,
                numberOfCentroids,
                normalizedData);

        Map<String, Double> bestScores = computeScores(userSelectedSongs, clusters, normalizedData);

        List<String> outputSongs = buildOutput(bestScores);

        CsvIO.writeLines(outputFile, outputSongs);
    }

    private static void validateArguments(String[] args) {
        checkMinimumArgs(args);
        int numberOfCentroids = parseNumberOfCentroids(args);
        checkCentroidCount(numberOfCentroids);
        List<String> selectedSongs = extractUserSongs(args);
        checkSongCount(selectedSongs, numberOfCentroids);
        checkDuplicates(selectedSongs);
    }

    private static void checkMinimumArgs(String[] args) {
        if (args.length < 5) {
            throw new IllegalArgumentException("invalid arguments");
        }
    }

    private static int parseNumberOfCentroids(String[] args) {
        try {
            return Integer.parseInt(args[3]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("invalid arguments");
        }
    }

    private static void checkCentroidCount(int numberOfCentroids) {
        if (numberOfCentroids < 1) {
            throw new IllegalArgumentException("invalid arguments");
        }
    }

    private static void checkSongCount(
            List<String> selectedSongs,
            int numberOfCentroids) {

        if (selectedSongs.size() < numberOfCentroids) {
            throw new IllegalArgumentException("invalid arguments");
        }
    }

    private static void checkDuplicates(List<String> selectedSongs) {
        if (new HashSet<>(selectedSongs).size() != selectedSongs.size()) {
            throw new IllegalArgumentException("duplicate selection");
        }
    }

    private static List<String> extractUserSongs(String[] args) {
        List<String> userSelectedSongs = new ArrayList<>();

        for (int argumentIndex = 4; argumentIndex < args.length; argumentIndex++) {
            userSelectedSongs.add(args[argumentIndex]);
        }

        return userSelectedSongs;
    }

    private static void applyPredictionsIfPossible(
            String inputFile,
            Map<String, Map<String, Integer>> ratingMatrix) {

        try {
            List<String> predictionLines = UserPredictionCalculator.buildPredictions(inputFile);

            PredictionMerger.apply(ratingMatrix, predictionLines);
        } catch (Exception ignored) {
            // If predictions are not possible, fall back to weighted missing-value filling.
        }

        MissingValueFiller.fill(ratingMatrix, inputFile);
    }

    private static void validateSelections(
            List<String> userSelectedSongs,
            Map<String, Map<String, Double>> normalizedData) {

        for (String song : userSelectedSongs) {
            if (!normalizedData.containsKey(song)) {
                throw new IllegalArgumentException("invalid selection");
            }
        }
    }

    private static Map<String, List<String>> buildClusters(
            List<String> userSelectedSongs,
            int numberOfCentroids,
            Map<String, Map<String, Double>> normalizedData) {

        List<String> centroidSeeds = userSelectedSongs.subList(0, numberOfCentroids);

        return KMeansClustering.cluster(normalizedData, centroidSeeds);
    }

    private static Map<String, Double> computeScores(
            List<String> userSelectedSongs,
            Map<String, List<String>> clusters,
            Map<String, Map<String, Double>> normalizedData) {

        Map<String, Double> bestScores = new HashMap<>();

        for (String sourceSong : userSelectedSongs) {

            String clusterKey = findCluster(sourceSong, clusters);

            if (clusterKey == null) {
                continue;
            }

            for (String candidateSong : clusters.get(clusterKey)) {

                if (candidateSong.equals(sourceSong)
                        || userSelectedSongs.contains(candidateSong)) {
                    continue;
                }

                double distance = computeDistance(
                        normalizedData.get(candidateSong),
                        normalizedData.get(sourceSong));

                double score = (distance == 0)
                        ? Double.POSITIVE_INFINITY
                        : 1.0 / distance;

                bestScores.put(
                        candidateSong,
                        Math.max(
                                bestScores.getOrDefault(
                                        candidateSong,
                                        Double.NEGATIVE_INFINITY),
                                score));
            }
        }

        return bestScores;
    }

    private static String findCluster(
            String song,
            Map<String, List<String>> clusters) {

        for (Map.Entry<String, List<String>> clusterEntry : clusters.entrySet()) {
            if (clusterEntry.getValue().contains(song)) {
                return clusterEntry.getKey();
            }
        }

        return null;
    }

    private static List<String> buildOutput(
            Map<String, Double> bestScores) {

        List<Map.Entry<String, Double>> sortedScores = new ArrayList<>(bestScores.entrySet());

        sortedScores.sort((firstEntry, secondEntry) -> {
            int comparison = Double.compare(
                    secondEntry.getValue(),
                    firstEntry.getValue());

            if (comparison != 0) {
                return comparison;
            }

            return firstEntry.getKey().compareTo(secondEntry.getKey());
        });

        List<String> outputSongs = new ArrayList<>();

        int recommendationLimit = Math.min(20, sortedScores.size());

        for (int resultIndex = 0; resultIndex < recommendationLimit; resultIndex++) {
            outputSongs.add(sortedScores.get(resultIndex).getKey());
        }

        if (outputSongs.isEmpty()) {
            throw new IllegalArgumentException(
                    "no songs to recommend. Songs may have been removed. "
                            + "Try with a larger file or fewer selections.");
        }

        return outputSongs;
    }

    private static double computeDistance(
            Map<String, Double> firstVector,
            Map<String, Double> secondVector) {

        double sumOfSquaredDifferences = 0.0;

        for (String key : firstVector.keySet()) {
            double difference = firstVector.get(key) - secondVector.get(key);
            sumOfSquaredDifferences += difference * difference;
        }

        return Math.sqrt(sumOfSquaredDifferences);
    }
}