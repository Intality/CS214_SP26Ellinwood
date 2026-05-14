import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class SongStatisticsCsvFormatterTest {

    @Test
    public void testHeader() {

        List<String> output = SongStatisticsCsvFormatter.format(Map.of());

        assertEquals(
                "song,number of ratings,mean,standard deviation",
                output.get(0));
    }

    @Test
    public void testSingleSongFormat() {

        SongStatistics stats = new SongStatistics();
        stats.addRating(5);

        List<String> output = SongStatisticsCsvFormatter.format(
                Map.of("song1", stats));

        assertTrue(output.get(1).startsWith("song1"));
    }
}