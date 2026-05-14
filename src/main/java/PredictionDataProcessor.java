import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.csv.CSVRecord;

/**
 * Builds the prediction context used by the rating prediction pipeline.
 *
 * This class parses rating records, builds user statistics, normalizes
 * ratings, calculates user similarity, and collects the full song set needed
 * for prediction.
 *
 * @author Shawn Ellinwood
 */

public class PredictionDataProcessor {

    /**
     * Builds a prediction context from a CSV file.
     *
     * @param filename the CSV file containing song, user, and rating records
     * @return the prediction context used by the prediction calculator
     * @throws IllegalArgumentException if the file cannot be read or contains
     *                                  invalid CSV data
     */
    public static PredictionContext buildContext(String filename) {
        return buildContextFromRecords(CsvIO.readRecords(filename));
    }

    /**
     * Builds a prediction context from already-loaded CSV lines.
     *
     * @param lines the CSV lines containing song, user, and rating records
     * @return the prediction context used by the prediction calculator
     * @throws IllegalArgumentException if the lines contain invalid CSV data
     */

    public static PredictionContext buildContext(List<String> lines) {
        return buildContextFromRecords(CsvIO.readRecordsFromLines(lines));
    }

    private static PredictionContext buildContextFromRecords(
            List<CSVRecord> records) {

        Map<String, Map<String, Double>> ratings = parseRatings(records);

        Map<String, SongStatistics> stats = buildUserStats(ratings);

        Map<String, Map<String, Double>> normalized = normalizeRatings(ratings, stats);

        Map<String, Map<String, Double>> similarity = buildUserSimilarity(normalized);

        Set<String> allSongs = collectAllSongs(ratings);

        return new PredictionContext(
                ratings,
                normalized,
                similarity,
                stats,
                allSongs);
    }

    private static Map<String, Map<String, Double>> parseRatings(
            List<CSVRecord> records) {

        Map<String, Map<String, Double>> ratings = new HashMap<>();

        for (CSVRecord record : records) {

            if (record.size() != 3) {
                throw new IllegalArgumentException("invalid CSV format");
            }

            String song = record.get(0).trim();
            String user = record.get(1).trim();
            double rating = Double.parseDouble(record.get(2).trim());

            ratings
                    .computeIfAbsent(user, unused -> new HashMap<>())
                    .put(song, rating);
        }

        return ratings;
    }

    private static Map<String, SongStatistics> buildUserStats(
            Map<String, Map<String, Double>> ratings) {

        Map<String, SongStatistics> stats = new HashMap<>();

        for (String user : ratings.keySet()) {

            SongStatistics statistics = new SongStatistics();

            for (double rating : ratings.get(user).values()) {
                statistics.addRating((int) rating);
            }

            stats.put(user, statistics);
        }

        return stats;
    }

    private static Map<String, Map<String, Double>> normalizeRatings(
            Map<String, Map<String, Double>> ratings,
            Map<String, SongStatistics> stats) {

        Map<String, Map<String, Double>> normalized = new HashMap<>();

        for (String user : ratings.keySet()) {

            SongStatistics stat = stats.get(user);

            double mean = stat.getMean();
            double standardDeviation = stat.getPopulationStandardDeviation();

            Map<String, Double> normalizedRatings = new HashMap<>();

            for (Map.Entry<String, Double> ratingEntry : ratings.get(user).entrySet()) {

                double value = ratingEntry.getValue();

                double normalizedValue = (standardDeviation == 0)
                        ? 0
                        : (value - mean) / standardDeviation;

                normalizedRatings.put(
                        ratingEntry.getKey(),
                        normalizedValue);
            }

            normalized.put(user, normalizedRatings);
        }

        return normalized;
    }

    private static Map<String, Map<String, Double>> buildUserSimilarity(
            Map<String, Map<String, Double>> normalizedRatingsByUser) {

        Map<String, Map<String, Double>> similarity = new HashMap<>();

        List<String> users = new ArrayList<>(normalizedRatingsByUser.keySet());

        for (String firstUser : users) {

            Map<String, Double> distancesByUser = new HashMap<>();

            for (String secondUser : users) {

                if (firstUser.equals(secondUser)) {
                    continue;
                }

                double distance = calculateDistance(
                        normalizedRatingsByUser.get(firstUser),
                        normalizedRatingsByUser.get(secondUser));

                distancesByUser.put(secondUser, distance);
            }

            similarity.put(firstUser, distancesByUser);
        }

        return similarity;
    }

    private static double calculateDistance(
            Map<String, Double> firstRatings,
            Map<String, Double> secondRatings) {

        double sumOfSquaredDifferences = 0.0;
        int sharedSongCount = 0;

        for (String song : firstRatings.keySet()) {

            if (!secondRatings.containsKey(song)) {
                continue;
            }

            double difference = firstRatings.get(song) - secondRatings.get(song);

            sumOfSquaredDifferences += difference * difference;
            sharedSongCount++;
        }

        if (sharedSongCount == 0) {
            return Double.NaN;
        }

        return Math.sqrt(sumOfSquaredDifferences);
    }

    private static Set<String> collectAllSongs(
            Map<String, Map<String, Double>> ratingsByUser) {

        Set<String> songs = new HashSet<>();

        for (Map<String, Double> ratingMap : ratingsByUser.values()) {
            songs.addAll(ratingMap.keySet());
        }

        return songs;
    }
}