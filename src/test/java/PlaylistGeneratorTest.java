import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class PlaylistGeneratorTest {

    private static final Path TEST_OUTPUT_DIRECTORY = Path.of("build", "test-output");

    @Test
    public void testPlaylistRunsAndCreatesFile() throws Exception {

        Files.createDirectories(TEST_OUTPUT_DIRECTORY);

        Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("test-playlist.csv");

        PlaylistGenerator.run(new String[] {
                "database/files/file3.csv",
                outputPath.toString(),
                "-s",
                "2",
                "song3",
                "song5"
        });

        assertTrue(Files.exists(outputPath));
    }

    @Test
    public void testPlaylistHasOutput() throws Exception {

        Files.createDirectories(TEST_OUTPUT_DIRECTORY);

        Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("test-playlist-content.csv");

        PlaylistGenerator.run(new String[] {
                "database/files/file3.csv",
                outputPath.toString(),
                "-s",
                "2",
                "song3",
                "song5"
        });

        List<String> lines = Files.readAllLines(outputPath);

        assertFalse(lines.isEmpty());
    }

    @Test
    public void testPlaylistDoesNotIncludeInputSongs() throws Exception {

        Files.createDirectories(TEST_OUTPUT_DIRECTORY);

        Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("test-playlist-filter.csv");

        PlaylistGenerator.run(new String[] {
                "database/files/file3.csv",
                outputPath.toString(),
                "-s",
                "2",
                "song3",
                "song5"
        });

        List<String> lines = Files.readAllLines(outputPath);

        for (String song : lines) {
            assertNotEquals("song3", song);
            assertNotEquals("song5", song);
        }
    }

    @Test
    public void testInvalidKThrows() {

        Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("invalid-k.csv");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> PlaylistGenerator.run(new String[] {
                        "database/files/file3.csv",
                        outputPath.toString(),
                        "-s",
                        "0",
                        "song3"
                }));

        assertEquals("invalid arguments", exception.getMessage());
    }

    @Test
    public void testDuplicateSongsThrows() {

        Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("duplicate-songs.csv");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> PlaylistGenerator.run(new String[] {
                        "database/files/file3.csv",
                        outputPath.toString(),
                        "-s",
                        "2",
                        "song3",
                        "song3"
                }));

        assertEquals("duplicate selection", exception.getMessage());
    }
}