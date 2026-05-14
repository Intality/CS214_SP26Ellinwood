import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class SongStatisticsCalculatorTest {

    @Test
    public void testCalculateSingleSong() {

        List<String> lines = List.of(
                "song1,user1,5",
                "song1,user2,3");

        Map<String, SongStatistics> result = SongStatisticsCalculator.calculate(lines);

        assertTrue(result.containsKey("song1"));
        assertEquals(2, result.get("song1").getRatingCount());
    }
}