import java.util.Map;
import java.util.Set;

/**
 * Stores the shared data needed during prediction calculations.
 *
 * This context object keeps related prediction data together so the
 * prediction pipeline does not have to pass several separate maps between
 * methods.
 *
 * @author Shawn Ellinwood
 */

@SuppressWarnings("PMD.ExcessiveParameterList") // Context object groups related prediction data.
public class PredictionContext {

    Map<String, Map<String, Double>> ratings;
    Map<String, Map<String, Double>> normalized;
    Map<String, Map<String, Double>> similarity;
    Map<String, SongStatistics> stats;
    Set<String> allSongs;

    /**
     * Creates a prediction context with rating, normalization, similarity,
     * statistics, and song-set data.
     *
     * @param ratings    the raw user-song rating matrix
     * @param normalized the normalized user-song rating matrix
     * @param similarity the user similarity matrix
     * @param stats      the song statistics used for prediction
     * @param allSongs   the full set of songs in the dataset
     */

    public PredictionContext(
            Map<String, Map<String, Double>> ratings,
            Map<String, Map<String, Double>> normalized,
            Map<String, Map<String, Double>> similarity,
            Map<String, SongStatistics> stats,
            Set<String> allSongs) {

        this.ratings = ratings;
        this.normalized = normalized;
        this.similarity = similarity;
        this.stats = stats;
        this.allSongs = allSongs;
    }
}