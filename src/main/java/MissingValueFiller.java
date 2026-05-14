import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.csv.CSVRecord;

/**
 * Fills missing ratings in a song-user rating matrix.
 *
 * The filler estimates missing values by combining each song's average rating
 * with each user's average rating. This allows the recommendation pipeline to
 * work with complete rating vectors before normalization and clustering.
 *
 * @author Shawn Ellinwood
 */

public class MissingValueFiller {

    /**
     * Fills missing ratings in the matrix using records read from a CSV file.
     *
     * @param matrix   the song-user rating matrix to complete
     * @param filename the CSV file containing song, user, and rating records
     */

    public static void fill(
            Map<String, Map<String, Integer>> matrix,
            String filename) {

        fillFromRecords(matrix, CsvIO.readRecords(filename));
    }

    /**
     * Fills missing ratings in the matrix using already-loaded CSV lines.
     *
     * @param matrix the song-user rating matrix to complete
     * @param lines  the CSV lines containing song, user, and rating records
     */

    public static void fill(
            Map<String, Map<String, Integer>> matrix,
            List<String> lines) {

        fillFromRecords(matrix, CsvIO.readRecordsFromLines(lines));
    }

    private static void fillFromRecords(
            Map<String, Map<String, Integer>> matrix,
            List<CSVRecord> records) {

        Map<String, SongStatistics> songStats = SongStatisticsCalculator.calculateFromRecordsForFill(records);

        Map<String, SongStatistics> userStats = buildUserStats(records);

        Set<String> allUsers = collectUsers(matrix);

        for (String song : matrix.keySet()) {

            Map<String, Integer> songRow = matrix.get(song);

            for (String user : allUsers) {

                if (!songRow.containsKey(user)) {

                    int value = computeWeighted(song, user, songStats, userStats);

                    songRow.put(user, value);
                }
            }
        }
    }

     /*
     * PMD flags this method for having four parameters. In this case, the
     * parameters are intentionally kept separate because the method needs the
     * song name, user name, song statistics map, and user statistics map to
     * calculate one missing rating. Grouping them into another object would add
     * extra structure for a small helper method.
     */
    
    @SuppressWarnings("PMD.ExcessiveParameterList")
    private static int computeWeighted(
            String song,
            String user,
            Map<String, SongStatistics> songStats,
            Map<String, SongStatistics> userStats) {

        SongStatistics songStat = songStats.get(song);
        SongStatistics userStat = userStats.get(user);

        if (songStat == null || userStat == null) {
            return 3;
        }

        double songMean = songStat.getMean();
        double userMean = userStat.getMean();

        int songCount = songStat.getRatingCount();
        int userCount = userStat.getRatingCount();

        double weighted = (songMean * songCount + userMean * userCount)
                / (songCount + userCount);

        return (int) Math.round(weighted);
    }

    private static Map<String, SongStatistics> buildUserStats(
            List<CSVRecord> records) {

        Map<String, SongStatistics> stats = new HashMap<>();

        for (CSVRecord record : records) {

            String user = record.get(1).trim();
            int rating = Integer.parseInt(record.get(2).trim());

            stats
                    .computeIfAbsent(user, unused -> new SongStatistics())
                    .addRating(rating);
        }

        return stats;
    }

    private static Set<String> collectUsers(
            Map<String, Map<String, Integer>> matrix) {

        Set<String> users = new HashSet<>();

        for (Map<String, Integer> row : matrix.values()) {
            users.addAll(row.keySet());
        }

        return users;
    }
}