import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class SongSimilarityCalculatorTest {

        @Test
        public void testUserAnalysisRemovesUncooperative() {

                List<String> lines = List.of(
                                "song1,user1,3",
                                "song2,user1,3",
                                "song1,user2,4",
                                "song2,user2,5");

                List<String> result = SongSimilarityCalculator.buildUserAnalysis(lines);

                boolean containsUser1 = result.stream().anyMatch(line -> line.contains("user1"));

                assertFalse(containsUser1);
        }

        @Test
        public void testNaNOutputExists() {

                List<String> lines = List.of(
                                "song1,user1,1",
                                "song2,user1,2",
                                "song1,user2,4",
                                "song3,user2,5");

                List<String> result = SongSimilarityCalculator.buildUserAnalysis(lines);

                boolean containsNaN = result.stream().anyMatch(line -> line.contains("NaN"));

                assertTrue(containsNaN);
        }

        @Test
        public void testSimilarityHeader() {

                List<String> lines = List.of(
                                "songA,user1,1",
                                "songB,user1,5",
                                "songA,user2,2",
                                "songB,user2,4");

                List<String> result = SongSimilarityCalculator.buildSongSimilarity(lines);

                assertEquals("name1,name2,similarity", result.get(0));
        }

        @Test
        public void testSimilarityEmptyInputThrows() {

                IllegalArgumentException exception = assertThrows(
                                IllegalArgumentException.class,
                                () -> SongSimilarityCalculator.buildSongSimilarity(List.of()));

                assertEquals(
                                "at least two cooperative users are required for song similarity",
                                exception.getMessage());
        }

        @Test
        public void testSimilaritySingleSongThrows() {

                List<String> lines = List.of(
                                "songA,user1,3",
                                "songA,user2,4");

                IllegalArgumentException exception = assertThrows(
                                IllegalArgumentException.class,
                                () -> SongSimilarityCalculator.buildSongSimilarity(lines));

                assertEquals(
                                "at least two cooperative users are required for song similarity",
                                exception.getMessage());
        }
}