import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.csv.CSVRecord;

/**
 * Calculates song rating statistics from CSV input.
 *
 * This class builds statistics for each song, including rating count,
 * mean, and population standard deviation data.
 *
 * @author Shawn Ellinwood
 */

public class SongStatisticsCalculator {

    /**
     * Calculates song statistics from a CSV file.
     *
     * @param filename the CSV file containing song, user, and rating records
     * @return a map of song names to their rating statistics
     */

    public static Map<String, SongStatistics> calculate(String filename) {
        return calculateFromRecords(CsvIO.readRecords(filename));
    }

    /**
     * Calculates song statistics from already-loaded CSV lines.
     *
     * @param lines the CSV lines containing song, user, and rating records
     * @return a map of song names to their rating statistics
     */

    public static Map<String, SongStatistics> calculate(List<String> lines) {
        return calculateFromRecords(CsvIO.readRecordsFromLines(lines));
    }

    private static Map<String, SongStatistics> calculateFromRecords(
            List<CSVRecord> records) {

        Map<String, SongStatistics> statisticsBySong = new HashMap<>();

        for (CSVRecord record : records) {

            String song = record.get(0).trim();
            int rating = Integer.parseInt(record.get(2).trim());

            if (rating < 1 || rating > 5) {
                throw new IllegalArgumentException(
                        "rating must be between 1 and 5");
            }

            statisticsBySong
                    .computeIfAbsent(song, unused -> new SongStatistics())
                    .addRating(rating);
        }

        return statisticsBySong;
    }

    /**
     * Calculates song statistics from parsed records for missing-value filling.
     *
     * @param records the parsed CSV records containing song, user, and rating
     *                data
     * @return a map of song names to their rating statistics
     */

    public static Map<String, SongStatistics> calculateFromRecordsForFill(
            List<CSVRecord> records) {

        Map<String, SongStatistics> statisticsBySong = new HashMap<>();

        for (CSVRecord record : records) {

            String song = record.get(0).trim();
            int rating = Integer.parseInt(record.get(2).trim());

            statisticsBySong
                    .computeIfAbsent(song, unused -> new SongStatistics())
                    .addRating(rating);
        }

        return statisticsBySong;
    }
}