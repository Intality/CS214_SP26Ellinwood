import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class SongStatisticsTest {

    @Test
    public void testAddRatingUpdatesMean() {

        SongStatistics stats = new SongStatistics();

        stats.addRating(5);
        stats.addRating(3);

        assertEquals(4.0, stats.getMean());
    }

    @Test
    public void testStdDevZeroSingleValue() {

        SongStatistics stats = new SongStatistics();

        stats.addRating(5);

        assertEquals(0.0, stats.getPopulationStandardDeviation());
    }
}