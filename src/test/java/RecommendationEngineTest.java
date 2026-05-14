import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class RecommendationEngineTest {

        private static final Path TEST_OUTPUT_DIRECTORY = Path.of("build", "test-output");

        @Test
        public void testRecommendationRunsAndCreatesFile() throws Exception {

                Files.createDirectories(TEST_OUTPUT_DIRECTORY);

                Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("test-rec.csv");

                RecommendationEngine.run(new String[] {
                                "database/files/file3.csv",
                                outputPath.toString(),
                                "-r",
                                "song3",
                                "song5"
                });

                assertTrue(Files.exists(outputPath));
        }

        @Test
        public void testOutputHasCorrectHeader() throws Exception {

                Files.createDirectories(TEST_OUTPUT_DIRECTORY);

                Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("test-rec-header.csv");

                RecommendationEngine.run(new String[] {
                                "database/files/file3.csv",
                                outputPath.toString(),
                                "-r",
                                "song3",
                                "song5"
                });

                List<String> lines = Files.readAllLines(outputPath);

                assertEquals("user choice,recommendation", lines.get(0));
        }

        @Test
        public void testRecommendationsDoNotIncludeSelectedSongs()
                        throws Exception {

                Files.createDirectories(TEST_OUTPUT_DIRECTORY);

                Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("test-rec-filter.csv");

                RecommendationEngine.run(new String[] {
                                "database/files/file3.csv",
                                outputPath.toString(),
                                "-r",
                                "song3",
                                "song5"
                });

                List<String> lines = Files.readAllLines(outputPath);

                for (int index = 1; index < lines.size(); index++) {
                        String[] parts = lines.get(index).split(",");
                        assertEquals(2, parts.length);

                        String recommendation = parts[1];

                        assertNotEquals("song3", recommendation);
                        assertNotEquals("song5", recommendation);
                }
        }

        @Test
        public void testOutputIsSorted() throws Exception {

                Files.createDirectories(TEST_OUTPUT_DIRECTORY);

                Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("test-rec-sort.csv");

                RecommendationEngine.run(new String[] {
                                "database/files/file3.csv",
                                outputPath.toString(),
                                "-r",
                                "song3",
                                "song5"
                });

                List<String> lines = Files.readAllLines(outputPath);
                List<String> data = lines.subList(1, lines.size());

                for (int index = 1; index < data.size(); index++) {
                        assertTrue(data.get(index - 1).compareTo(data.get(index)) <= 0);
                }
        }

        @Test
        public void testNoSelectionThrows() {

                Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("no-selection.csv");

                IllegalArgumentException exception = assertThrows(
                                IllegalArgumentException.class,
                                () -> RecommendationEngine.run(new String[] {
                                                "database/files/file3.csv",
                                                outputPath.toString(),
                                                "-r"
                                }));

                assertTrue(exception.getMessage() != null
                                && !exception.getMessage().isEmpty());
        }

        @Test
        public void testDuplicateSelectionThrows() {

                Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("duplicate-selection.csv");

                IllegalArgumentException exception = assertThrows(
                                IllegalArgumentException.class,
                                () -> RecommendationEngine.run(new String[] {
                                                "database/files/file3.csv",
                                                outputPath.toString(),
                                                "-r",
                                                "song1",
                                                "song1"
                                }));

                assertTrue(exception.getMessage() != null
                                && !exception.getMessage().isEmpty());
        }

        @Test
        public void testInvalidSongThrows() {

                Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("invalid-song.csv");

                IllegalArgumentException exception = assertThrows(
                                IllegalArgumentException.class,
                                () -> RecommendationEngine.run(new String[] {
                                                "database/files/file3.csv",
                                                outputPath.toString(),
                                                "-r",
                                                "song999"
                                }));

                assertTrue(exception.getMessage() != null
                                && !exception.getMessage().isEmpty());
        }

        @Test
        public void testNotEnoughSongsThrows() {

                Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("not-enough-songs.csv");

                IllegalArgumentException exception = assertThrows(
                                IllegalArgumentException.class,
                                () -> RecommendationEngine.run(new String[] {
                                                "database/files/one_song.csv",
                                                outputPath.toString(),
                                                "-r",
                                                "song1"
                                }));

                assertTrue(exception.getMessage() != null
                                && !exception.getMessage().isEmpty());
        }

        @Test
        public void testNoRecommendationsThrows() {

                Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("no-recommendations.csv");

                IllegalArgumentException exception = assertThrows(
                                IllegalArgumentException.class,
                                () -> RecommendationEngine.run(new String[] {
                                                "database/files/file3.csv",
                                                outputPath.toString(),
                                                "-r",
                                                "song1",
                                                "song2",
                                                "song3",
                                                "song4",
                                                "song5",
                                                "song6"
                                }));

                assertTrue(exception.getMessage() != null
                                && !exception.getMessage().isEmpty());
        }
}