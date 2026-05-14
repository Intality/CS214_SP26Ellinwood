import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;

public class PredictionContextTest {

    @Test
    public void testContextStoresData() {

        PredictionContext context = new PredictionContext(
                Map.of(),
                Map.of(),
                Map.of(),
                Map.of(),
                Set.of());

        assertNotNull(context.ratings);
        assertNotNull(context.normalized);
        assertNotNull(context.similarity);
        assertNotNull(context.stats);
        assertNotNull(context.allSongs);
    }
}