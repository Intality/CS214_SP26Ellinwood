import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Normalizes song rating vectors.
 *
 * Each song's ratings are converted into normalized values by subtracting
 * the song mean and dividing by the song's standard deviation. If a song has
 * no rating variation, its normalized values are set to zero.
 *
 * @author Shawn Ellinwood
 */

public class SongNormalizer {

    /**
     * Normalizes each song's user ratings.
     *
     * @param matrix the song-user rating matrix
     * @return a normalized song-user rating matrix
     */
    
    public static Map<String, Map<String, Double>> normalize(
            Map<String, Map<String, Integer>> matrix) {

        Map<String, Map<String, Double>> normalized = new HashMap<>();

        for (String song : matrix.keySet()) {

            Map<String, Integer> userRatings = matrix.get(song);

            double mean = computeMean(userRatings.values());
            double standardDeviation = computeStandardDeviation(
                    userRatings.values(),
                    mean);

            Map<String, Double> normalizedRow = new HashMap<>();

            for (Map.Entry<String, Integer> entry : userRatings.entrySet()) {

                double value = entry.getValue();

                double normalizedValue;
                if (standardDeviation == 0) {
                    normalizedValue = 0;
                } else {
                    normalizedValue = (value - mean) / standardDeviation;
                }

                normalizedRow.put(entry.getKey(), normalizedValue);
            }

            normalized.put(song, normalizedRow);
        }

        return normalized;
    }

    private static double computeMean(Collection<Integer> values) {

        double sum = 0.0;

        for (int value : values) {
            sum += value;
        }

        return sum / values.size();
    }

    private static double computeStandardDeviation(
            Collection<Integer> values,
            double mean) {

        double sum = 0.0;

        for (int value : values) {
            double difference = value - mean;
            sum += difference * difference;
        }

        return Math.sqrt(sum / values.size());
    }
}