import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.csv.CSVRecord;

/**
 * Builds a song-user rating matrix from CSV input.
 *
 * The matrix maps each song to a map of users and their integer ratings.
 * This structure is used by the recommendation, prediction, and clustering
 * parts of the project.
 *
 * @author Shawn Ellinwood
 */

public class RatingMatrixBuilder {

    /**
     * Builds a rating matrix from a CSV file.
     *
     * @param filename the CSV file containing song, user, and rating records
     * @return a song-user rating matrix
     */

    public static Map<String, Map<String, Integer>> build(String filename) {
        return buildFromRecords(CsvIO.readRecords(filename));
    }

    /**
     * Builds a rating matrix from already-loaded CSV lines.
     *
     * @param lines the CSV lines containing song, user, and rating records
     * @return a song-user rating matrix
     */

    public static Map<String, Map<String, Integer>> build(
            List<String> lines) {
        return buildFromRecords(CsvIO.readRecordsFromLines(lines));
    }

    private static Map<String, Map<String, Integer>> buildFromRecords(
            List<CSVRecord> records) {

        Map<String, Map<String, Integer>> matrix = new LinkedHashMap<>();

        for (CSVRecord record : records) {

            String song = record.get(0).trim();
            String user = record.get(1).trim();
            int rating = Integer.parseInt(record.get(2).trim());

            matrix.putIfAbsent(song, new LinkedHashMap<>());
            matrix.get(song).put(user, rating);
        }

        return matrix;
    }
}