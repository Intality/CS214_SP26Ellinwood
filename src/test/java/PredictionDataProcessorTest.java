import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class PredictionDataProcessorTest {

        @Test
        public void testBuildContextNotNull() {

                List<String> lines = List.of(
                                "song1,user1,5",
                                "song2,user1,4");

                PredictionContext context = PredictionDataProcessor.buildContext(lines);

                assertNotNull(context);
        }

        @Test
        public void testContextContainsSongs() {

                List<String> lines = List.of(
                                "song1,user1,5",
                                "song2,user2,3");

                PredictionContext context = PredictionDataProcessor.buildContext(lines);

                assertTrue(context.allSongs.contains("song1"));
                assertTrue(context.allSongs.contains("song2"));
        }

        @Test
        public void testInvalidCSVThrows() {

                List<String> bad = List.of("bad,input");

                IllegalArgumentException exception = assertThrows(
                                IllegalArgumentException.class,
                                () -> PredictionDataProcessor.buildContext(bad));

                assertEquals("invalid CSV format", exception.getMessage());
        }
}