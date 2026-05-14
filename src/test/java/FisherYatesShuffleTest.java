import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class FisherYatesShuffleTest {

        @Test
        public void testShuffleKeepsSameSongs() {

                List<String> originalSongs = List.of(
                                "November Rain",
                                "Hotel California",
                                "Sweet Child O' Mine");

                List<String> shuffledSongs = FisherYatesShuffle.shuffle(
                                originalSongs,
                                new Random(1));

                assertEquals(originalSongs.size(), shuffledSongs.size());
                assertTrue(shuffledSongs.containsAll(originalSongs));
                assertTrue(originalSongs.containsAll(shuffledSongs));
        }

        @Test
        public void testShuffleDoesNotChangeOriginalList() {

                List<String> originalSongs = List.of(
                                "Bohemian Rhapsody",
                                "Stairway to Heaven",
                                "Dream On");

                List<String> shuffledSongs = FisherYatesShuffle.shuffle(
                                originalSongs,
                                new Random(2));

                assertEquals(
                                List.of("Bohemian Rhapsody", "Stairway to Heaven", "Dream On"),
                                originalSongs);
                assertNotSame(originalSongs, shuffledSongs);
        }

        @Test
        public void testShuffleSingleSongStillWorks() {

                List<String> shuffledSongs = FisherYatesShuffle.shuffle(
                                List.of("One Song"),
                                new Random(3));

                assertEquals(List.of("One Song"), shuffledSongs);
        }

        @Test
        public void testShuffleEmptyListStillWorks() {

                List<String> shuffledSongs = FisherYatesShuffle.shuffle(
                                List.of(),
                                new Random(4));

                assertTrue(shuffledSongs.isEmpty());
        }

        @Test
        public void testShuffleNullThrows() {

                assertThrows(
                                IllegalArgumentException.class,
                                () -> FisherYatesShuffle.shuffle(null, new Random(5)));
        }
}