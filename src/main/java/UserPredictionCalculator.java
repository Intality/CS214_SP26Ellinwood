import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Builds predicted song ratings for missing user-song pairs.
 *
 * This class uses prediction context data, including normalized ratings and
 * user similarity distances, to estimate ratings that users have not provided.
 *
 * @author Shawn Ellinwood
 */

public class UserPredictionCalculator {

    /**
     * Builds prediction output from a CSV file.
     *
     * @param filename the CSV file containing song, user, and rating records
     * @return formatted prediction output lines
     */

    public static List<String> buildPredictions(String filename) {
        return buildPredictions(
                PredictionDataProcessor.buildContext(filename));
    }

    /**
     * Builds prediction output from already-loaded CSV lines.
     *
     * @param lines the CSV lines containing song, user, and rating records
     * @return formatted prediction output lines
     */

    public static List<String> buildPredictions(List<String> lines) {
        return buildPredictions(
                PredictionDataProcessor.buildContext(lines));
    }

    private static List<String> buildPredictions(
            PredictionContext context) {

        validatePredictionPossible(context);

        List<String> output = new ArrayList<>();
        output.add("song,user,predicted rating");

        List<String> users = new ArrayList<>(context.ratings.keySet());
        List<String> songs = new ArrayList<>(context.allSongs);

        Collections.sort(users);
        Collections.sort(songs);

        for (String song : songs) {
            for (String user : users) {

                Double rating = context.ratings
                        .getOrDefault(user, Map.of())
                        .get(song);

                if (rating == null) {
                    output.add(song + ","
                            + user + ","
                            + predict(context, user, song));
                }
            }
        }

        return output;
    }

    private static String predict(
            PredictionContext context,
            String user,
            String song) {

        Double normalized = findPrediction(context, user, song);

        if (normalized == null) {
            return "NaN";
        }

        return convertToRating(context, user, normalized);
    }

    private static Double findPrediction(
            PredictionContext context,
            String user,
            String song) {

        for (Map.Entry<String, Double> entry : getSortedSimilarUsers(context, user)) {

            String otherUser = entry.getKey();
            Double distance = entry.getValue();

            if (distance == null || Double.isNaN(distance)) {
                continue;
            }

            Double normalized = context.normalized
                    .getOrDefault(otherUser, Map.of())
                    .get(song);

            if (normalized != null) {
                return normalized;
            }
        }

        return null;
    }

    private static List<Map.Entry<String, Double>> getSortedSimilarUsers(
            PredictionContext context,
            String user) {

        List<Map.Entry<String, Double>> list = new ArrayList<>(
                context.similarity
                        .getOrDefault(user, Map.of())
                        .entrySet());

        list.removeIf(entry -> entry.getValue() == null || Double.isNaN(entry.getValue()));

        list.sort(Map.Entry.comparingByValue());

        return list;
    }

    private static String convertToRating(
            PredictionContext context,
            String user,
            double normalized) {

        SongStatistics stats = context.stats.get(user);

        double raw = normalized * stats.getPopulationStandardDeviation()
                + stats.getMean();

        int rounded = (int) Math.round(raw);

        return String.valueOf(Math.max(1, Math.min(5, rounded)));
    }

    private static void validatePredictionPossible(
            PredictionContext context) {

        if (context.ratings.size() < 2) {
            throw new IllegalArgumentException(
                    "at least two cooperative users are required for prediction");
        }

        boolean hasMissingRatings = false;

        for (Map<String, Double> userRatings : context.ratings.values()) {
            if (userRatings.size() < context.allSongs.size()) {
                hasMissingRatings = true;
                break;
            }
        }

        if (!hasMissingRatings) {
            throw new IllegalArgumentException(
                    "no predictions to be made");
        }
    }
}