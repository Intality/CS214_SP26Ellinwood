import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.csv.CSVRecord;

/**
 * Merges predicted ratings into an existing song-user rating matrix.
 *
 * This class is used after prediction output has been generated so later
 * recommendation steps can work with a more complete rating matrix.
 *
 * @author Shawn Ellinwood
 */

public class PredictionMerger {

    private static final int HEADER_INDEX = 0;
    private static final int SONG_INDEX = 0;
    private static final int USER_INDEX = 1;
    private static final int RATING_INDEX = 2;
    private static final String NOT_A_NUMBER = "NaN";

    /**
     * Applies non-NaN predicted ratings to the rating matrix.
     *
     * @param matrix      the song-user rating matrix to update
     * @param predictions prediction output lines with song, user, and rating
     */
    
    public static void apply(
            Map<String, Map<String, Integer>> matrix,
            List<String> predictions) {

        List<CSVRecord> records = CsvIO.readRecordsFromLines(predictions);

        for (int recordIndex = HEADER_INDEX + 1; recordIndex < records.size(); recordIndex++) {

            CSVRecord record = records.get(recordIndex);

            String song = record.get(SONG_INDEX).trim();
            String user = record.get(USER_INDEX).trim();
            String value = record.get(RATING_INDEX).trim();

            if (value.equals(NOT_A_NUMBER)) {
                continue;
            }

            int rating = Integer.parseInt(value);

            matrix.putIfAbsent(song, new HashMap<>());
            matrix.get(song).put(user, rating);
        }
    }
}