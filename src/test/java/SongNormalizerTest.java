import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class SongNormalizerTest {

    @Test
    public void testNormalizationProducesZeroMean() {

        Map<String, Map<String, Integer>> matrix = new HashMap<>();

        matrix.put("song1", Map.of("u1", 1, "u2", 3, "u3", 5));

        Map<String, Map<String, Double>> normalized = SongNormalizer.normalize(matrix);

        double sum = 0;

        for (double value : normalized.get("song1").values()) {
            sum += value;
        }

        assertEquals(0.0, sum, 0.0001);
    }
}