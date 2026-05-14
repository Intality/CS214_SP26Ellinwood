import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.csv.CSVRecord;

/**
 * Removes songs that do not have enough rating variety.
 *
 * Songs with only one distinct rating are removed because they do not provide
 * useful variation for recommendation or clustering calculations.
 *
 * @author Shawn Ellinwood
 */

public class SongFilter {

    /**
     * Removes songs from the matrix when their original ratings have low
     * variance.
     *
     * @param matrix        the song-user rating matrix to filter
     * @param originalLines the original CSV lines containing song, user,
     *                      and rating records
     */

    public static void removeLowVarianceSongs(
            Map<String, Map<String, Integer>> matrix,
            List<String> originalLines) {

        Map<String, Set<Integer>> originalRatings = buildOriginalRatings(originalLines);

        Iterator<Map.Entry<String, Map<String, Integer>>> iterator = matrix.entrySet().iterator();

        while (iterator.hasNext()) {

            Map.Entry<String, Map<String, Integer>> entry = iterator.next();

            String song = entry.getKey();

            Set<Integer> distinct = originalRatings.get(song);

            if (distinct == null || distinct.size() <= 1) {
                iterator.remove();
            }
        }
    }

    /**
     * Removes songs from the matrix when their current ratings have low
     * variance.
     *
     * @param matrix the song-user rating matrix to filter
     */
    
    public static void removeLowVarianceSongs(
            Map<String, Map<String, Integer>> matrix) {

        Iterator<Map.Entry<String, Map<String, Integer>>> iterator = matrix.entrySet().iterator();

        while (iterator.hasNext()) {

            Map.Entry<String, Map<String, Integer>> entry = iterator.next();

            Collection<Integer> ratings = entry.getValue().values();

            Set<Integer> distinct = new HashSet<>(ratings);

            if (distinct.size() <= 1) {
                iterator.remove();
            }
        }
    }

    private static Map<String, Set<Integer>> buildOriginalRatings(
            List<String> originalLines) {

        Map<String, Set<Integer>> originalRatings = new HashMap<>();

        List<CSVRecord> records = CsvIO.readRecordsFromLines(originalLines);

        for (CSVRecord record : records) {

            if (record.size() != 3) {
                continue;
            }

            String song = record.get(0).trim();
            int rating = Integer.parseInt(record.get(2).trim());

            originalRatings
                    .computeIfAbsent(song, unused -> new HashSet<>())
                    .add(rating);
        }

        return originalRatings;
    }
}