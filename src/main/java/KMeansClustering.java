import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * Groups songs into clusters using K-means clustering.
 *
 * The selected songs are used as the initial centroids, and each song is
 * assigned to the closest centroid based on Euclidean distance between
 * normalized rating vectors.
 *
 * @author Shawn Ellinwood
 */

public class KMeansClustering {

    /**
     * Clusters normalized song rating data around the selected songs.
     *
     * @param normalized    the normalized rating matrix, where each song maps
     *                      to user rating values
     * @param selectedSongs the songs used as the initial centroids
     * @return a map where each centroid song maps to the songs assigned
     *         to that cluster
     * @throws IllegalArgumentException if selected songs contain duplicates,
     *                                  if a selected song is missing, or if
     *                                  normalized rating data is incomplete
     */

    public static Map<String, List<String>> cluster(
            Map<String, Map<String, Double>> normalized,
            List<String> selectedSongs) {

        validateSelection(normalized, selectedSongs);

        Map<String, Map<String, Double>> centroids = initializeCentroids(normalized, selectedSongs);

        Map<String, List<String>> clusters = new HashMap<>();

        for (int iteration = 0; iteration < 5; iteration++) {

            clusters = assignClusters(normalized, centroids);

            updateCentroids(normalized, clusters, centroids);
        }

        return clusters;
    }

    private static void validateSelection(
            Map<String, Map<String, Double>> normalized,
            List<String> selectedSongs) {

        if (new HashSet<>(selectedSongs).size() != selectedSongs.size()) {
            throw new IllegalArgumentException("duplicate selection");
        }

        for (String selectedSong : selectedSongs) {
            if (!normalized.containsKey(selectedSong)) {
                throw new IllegalArgumentException("invalid selection");
            }
        }
    }

    private static Map<String, Map<String, Double>> initializeCentroids(
            Map<String, Map<String, Double>> normalized,
            List<String> selectedSongs) {

        Map<String, Map<String, Double>> centroids = new HashMap<>();

        for (String selectedSong : selectedSongs) {
            centroids.put(selectedSong,
                    new HashMap<>(normalized.get(selectedSong)));
        }

        return centroids;
    }

    private static Map<String, List<String>> assignClusters(
            Map<String, Map<String, Double>> normalized,
            Map<String, Map<String, Double>> centroids) {

        Map<String, List<String>> clusters = new HashMap<>();

        for (String centroidKey : centroids.keySet()) {
            clusters.put(centroidKey, new ArrayList<>());
        }

        for (String song : normalized.keySet()) {

            String closestCentroid = findClosestCentroid(song, normalized, centroids);

            clusters.get(closestCentroid).add(song);
        }

        return clusters;
    }

    private static void updateCentroids(
            Map<String, Map<String, Double>> normalized,
            Map<String, List<String>> clusters,
            Map<String, Map<String, Double>> centroids) {

        for (String centroidKey : clusters.keySet()) {

            List<String> clusterSongs = clusters.get(centroidKey);

            if (clusterSongs.isEmpty()) {
                continue;
            }

            Map<String, Double> newCentroid = new HashMap<>();

            for (String user : normalized.values().iterator().next().keySet()) {

                double total = 0.0;

                for (String song : clusterSongs) {

                    Double value = normalized.get(song).get(user);

                    if (value == null) {
                        throw new IllegalArgumentException(
                                "normalized data missing");
                    }

                    total += value;
                }

                newCentroid.put(user, total / clusterSongs.size());
            }

            centroids.put(centroidKey, newCentroid);
        }
    }

    private static String findClosestCentroid(
            String song,
            Map<String, Map<String, Double>> normalized,
            Map<String, Map<String, Double>> centroids) {

        double minDistance = Double.MAX_VALUE;
        String closestCentroid = null;

        for (String centroidKey : centroids.keySet()) {

            double distance = computeDistance(
                    normalized.get(song),
                    centroids.get(centroidKey));

            if (distance < minDistance) {
                minDistance = distance;
                closestCentroid = centroidKey;
            }
        }

        return closestCentroid;
    }

    private static double computeDistance(
            Map<String, Double> firstVector,
            Map<String, Double> secondVector) {

        double sum = 0.0;

        for (String key : firstVector.keySet()) {

            Double firstValue = firstVector.get(key);
            Double secondValue = secondVector.get(key);

            if (firstValue == null || secondValue == null) {
                throw new IllegalArgumentException("normalized data missing");
            }

            double difference = firstValue - secondValue;
            sum += difference * difference;
        }

        return Math.sqrt(sum);
    }
}