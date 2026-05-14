import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class KMeansClusteringTest {

    @Test
    public void testClustersCreatedForEachSelection() {

        Map<String, Map<String, Double>> data = new HashMap<>();

        data.put("song1", Map.of("u1", 1.0));
        data.put("song2", Map.of("u1", 2.0));
        data.put("song3", Map.of("u1", 3.0));

        List<String> selected = List.of("song1", "song3");

        Map<String, List<String>> result = KMeansClustering.cluster(data, selected);

        assertEquals(2, result.size());
    }

    @Test
    public void testAllSongsAssignedToACluster() {

        Map<String, Map<String, Double>> data = new HashMap<>();

        data.put("song1", Map.of("u1", 1.0));
        data.put("song2", Map.of("u1", 2.0));
        data.put("song3", Map.of("u1", 3.0));

        List<String> selected = List.of("song1", "song2");

        Map<String, List<String>> result = KMeansClustering.cluster(data, selected);

        int totalAssigned = 0;

        for (List<String> cluster : result.values()) {
            totalAssigned += cluster.size();
        }

        assertEquals(3, totalAssigned);
    }

    @Test
    public void testInvalidSelectionThrows() {

        Map<String, Map<String, Double>> data = new HashMap<>();

        data.put("song1", Map.of("u1", 1.0));

        List<String> selected = List.of("song999");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> KMeansClustering.cluster(data, selected));

        assertEquals("invalid selection", exception.getMessage());
    }

    @Test
    public void testDuplicateSelectionThrows() {

        Map<String, Map<String, Double>> data = new HashMap<>();

        data.put("song1", Map.of("u1", 1.0));
        data.put("song2", Map.of("u1", 2.0));

        List<String> selected = List.of("song1", "song1");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> KMeansClustering.cluster(data, selected));

        assertEquals("duplicate selection", exception.getMessage());
    }

    @Test
    public void testTieBreakUsesFirstSelection() {

        Map<String, Map<String, Double>> data = new HashMap<>();

        data.put("song1", Map.of("u1", 0.0));
        data.put("song2", Map.of("u1", 2.0));
        data.put("song3", Map.of("u1", 1.0));

        List<String> selected = List.of("song1", "song2");

        Map<String, List<String>> result = KMeansClustering.cluster(data, selected);

        assertTrue(result.get("song1").contains("song3"));
    }

    @Test
    public void testCentroidMovesAfterIterations() {

        Map<String, Map<String, Double>> data = new HashMap<>();

        data.put("song1", Map.of("u1", 0.0));
        data.put("song2", Map.of("u1", 0.1));
        data.put("song3", Map.of("u1", 9.9));
        data.put("song4", Map.of("u1", 10.0));

        List<String> selected = List.of("song1", "song3");

        Map<String, List<String>> result = KMeansClustering.cluster(data, selected);

        assertTrue(result.get("song1").contains("song2"));
        assertTrue(result.get("song3").contains("song4"));
    }

    @Test
    public void testClusterMayBeEmptyButStillExists() {

        Map<String, Map<String, Double>> data = new HashMap<>();

        data.put("song1", Map.of("u1", 1.0));
        data.put("song2", Map.of("u1", 1.1));

        List<String> selected = List.of("song1", "song2");

        Map<String, List<String>> result = KMeansClustering.cluster(data, selected);

        assertEquals(2, result.size());
    }

    @Test
    public void testSingleClusterAllSongs() {

        Map<String, Map<String, Double>> data = new HashMap<>();

        data.put("song1", Map.of("u1", 1.0));
        data.put("song2", Map.of("u1", 1.1));
        data.put("song3", Map.of("u1", 1.2));

        List<String> selected = List.of("song1");

        Map<String, List<String>> result = KMeansClustering.cluster(data, selected);

        assertEquals(1, result.size());
        assertEquals(3, result.get("song1").size());
    }

    @Test
    public void testNormalizedDataMissingThrows() {

        Map<String, Map<String, Double>> data = new HashMap<>();

        data.put("song1", Map.of("u1", 1.0));
        data.put("song2", new HashMap<>());

        List<String> selected = List.of("song1");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> KMeansClustering.cluster(data, selected));

        assertEquals("normalized data missing", exception.getMessage());
    }
}