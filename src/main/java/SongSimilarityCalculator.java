import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.csv.CSVRecord;

/**
 * Builds user analysis and song similarity output.
 *
 * This class supports the PA2 user analysis mode and the PA3 song similarity
 * mode. It removes uncooperative users, normalizes ratings by user, and
 * computes song-to-song similarity using Euclidean distance.
 *
 * @author Shawn Ellinwood
 */

public class SongSimilarityCalculator {

    /**
     * Builds user analysis output from a CSV file.
     *
     * @param filename the CSV file containing song, user, and rating records
     * @return formatted user analysis output lines
     */

    public static List<String> buildUserAnalysis(String filename) {
        return buildUserAnalysisFromRecords(CsvIO.readRecords(filename));
    }

    /**
     * Builds user analysis output from already-loaded CSV lines.
     *
     * @param lines the CSV lines containing song, user, and rating records
     * @return formatted user analysis output lines
     */

    public static List<String> buildUserAnalysis(List<String> lines) {
        return buildUserAnalysisFromRecords(CsvIO.readRecordsFromLines(lines));
    }

    /**
     * Builds song similarity output from a CSV file.
     *
     * @param filename the CSV file containing song, user, and rating records
     * @return formatted song similarity output lines
     */

    public static List<String> buildSongSimilarity(String filename) {
        return buildSongSimilarityFromRecords(CsvIO.readRecords(filename));
    }

    /**
     * Builds song similarity output from already-loaded CSV lines.
     *
     * @param lines the CSV lines containing song, user, and rating records
     * @return formatted song similarity output lines
     */

    public static List<String> buildSongSimilarity(List<String> lines) {
        return buildSongSimilarityFromRecords(CsvIO.readRecordsFromLines(lines));
    }

    private static List<String> buildUserAnalysisFromRecords(
            List<CSVRecord> records) {

        Map<String, Map<String, Double>> userRatings = parseAndFilter(records);

        List<String> users = new ArrayList<>(userRatings.keySet());
        Set<String> songSet = collectSongs(userRatings);

        List<String> songs = new ArrayList<>(songSet);

        Collections.sort(users);
        Collections.sort(songs);

        List<String> output = new ArrayList<>();
        output.add(String.join(",", "username", "song", "rating"));

        for (String user : users) {
            for (String song : songs) {

                Double rating = userRatings.get(user).get(song);

                output.add(
                        String.join(",",
                                user,
                                song,
                                rating == null
                                        ? "NaN"
                                        : rating.toString()));
            }
        }

        return output;
    }

    private static List<String> buildSongSimilarityFromRecords(
            List<CSVRecord> records) {

        Map<String, Map<String, Double>> userRatings = parseAndFilter(records);

        if (userRatings.size() < 2) {
            throw new IllegalArgumentException(
                    "at least two cooperative users are required for song similarity");
        }

        Map<String, Map<String, Double>> songRatings = normalizeRatings(userRatings);

        List<String> songs = new ArrayList<>(songRatings.keySet());
        Collections.sort(songs);

        List<String> output = new ArrayList<>();
        output.add(String.join(",", "name1", "name2", "similarity"));

        for (int firstSongIndex = 0; firstSongIndex < songs.size(); firstSongIndex++) {

            for (int secondSongIndex = firstSongIndex + 1; secondSongIndex < songs.size(); secondSongIndex++) {

                String firstSong = songs.get(firstSongIndex);
                String secondSong = songs.get(secondSongIndex);

                double distance = calculateDistance(
                        songRatings.get(firstSong),
                        songRatings.get(secondSong));

                output.add(
                        String.join(",",
                                firstSong,
                                secondSong,
                                String.valueOf(distance)));
            }
        }

        return output;
    }

    private static Map<String, Map<String, Double>> parseAndFilter(
            List<CSVRecord> records) {

        Map<String, Map<String, Double>> userRatings = new HashMap<>();
        Map<String, Set<Double>> distinctRatings = new HashMap<>();

        for (CSVRecord record : records) {

            String song = record.get(0).trim();
            String user = record.get(1).trim();
            double rating = Double.parseDouble(record.get(2).trim());

            userRatings
                    .computeIfAbsent(user, unused -> new HashMap<>())
                    .put(song, rating);

            distinctRatings
                    .computeIfAbsent(user, unused -> new HashSet<>())
                    .add(rating);
        }

        userRatings.entrySet().removeIf(
                entry -> distinctRatings
                        .get(entry.getKey())
                        .size() <= 1);

        return userRatings;
    }

    private static Map<String, Map<String, Double>> normalizeRatings(
            Map<String, Map<String, Double>> userRatings) {

        Map<String, Map<String, Double>> songRatings = new HashMap<>();

        for (String user : userRatings.keySet()) {

            Map<String, Double> ratings = userRatings.get(user);

            SongStatistics stats = new SongStatistics();

            for (double rating : ratings.values()) {
                stats.addRating((int) rating);
            }

            double mean = stats.getMean();
            double standardDeviation = stats.getPopulationStandardDeviation();

            for (String song : ratings.keySet()) {

                double normalizedRating = standardDeviation == 0
                        ? 0
                        : (ratings.get(song) - mean)
                                / standardDeviation;

                songRatings
                        .computeIfAbsent(song, unused -> new HashMap<>())
                        .put(user, normalizedRating);
            }
        }

        return songRatings;
    }

    private static double calculateDistance(
            Map<String, Double> firstRatings,
            Map<String, Double> secondRatings) {

        double sumOfSquaredDifferences = 0;
        int sharedRatings = 0;

        for (String user : firstRatings.keySet()) {

            if (!secondRatings.containsKey(user)) {
                continue;
            }

            double difference = firstRatings.get(user) - secondRatings.get(user);

            sumOfSquaredDifferences += difference * difference;
            sharedRatings++;
        }

        return sharedRatings == 0
                ? Double.NaN
                : Math.sqrt(sumOfSquaredDifferences);
    }

    private static Set<String> collectSongs(
            Map<String, Map<String, Double>> userRatings) {

        Set<String> songs = new HashSet<>();

        for (Map<String, Double> ratingsBySong : userRatings.values()) {
            songs.addAll(ratingsBySong.keySet());
        }

        return songs;
    }
}