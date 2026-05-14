import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class NextSongGeneratorTest {

        @TempDir
        Path tempDirectory;

        @Test
        public void testRunCreatesNextSongFile() throws IOException {

                Path playlistFile = createPlaylistFile(
                                "November Rain",
                                "Hotel California",
                                "Sweet Child O' Mine");
                Path outputFile = tempDirectory.resolve("nextsong.csv");

                NextSongGenerator.run(
                                playlistFile.toString(),
                                outputFile.toString());

                String output = Files.readString(outputFile);

                assertTrue(Files.exists(outputFile));
                assertFalse(output.trim().isEmpty());
                assertTrue(containsAnySong(output));
        }

        @Test
        public void testRunWithHistoryCreatesOutputAndHistory()
                        throws IOException {

                Path playlistFile = createPlaylistFile(
                                "November Rain",
                                "Hotel California",
                                "Sweet Child O' Mine");
                Path outputFile = tempDirectory.resolve("nextsong.csv");
                Path historyFile = tempDirectory.resolve("history.txt");

                NextSongGenerator.run(
                                playlistFile.toString(),
                                outputFile.toString(),
                                historyFile.toString());

                String output = Files.readString(outputFile);
                String history = Files.readString(historyFile);

                assertTrue(Files.exists(outputFile));
                assertTrue(Files.exists(historyFile));
                assertFalse(output.trim().isEmpty());
                assertFalse(history.trim().isEmpty());
        }

        @Test
        public void testHistorySkipsPreviouslyPlayedSong() throws IOException {

                Path playlistFile = createPlaylistFile("Alpha", "Beta");
                Path outputFile = tempDirectory.resolve("nextsong.csv");
                Path historyFile = tempDirectory.resolve("history.txt");

                Files.writeString(historyFile, "Alpha" + System.lineSeparator());

                NextSongGenerator.run(
                                playlistFile.toString(),
                                outputFile.toString(),
                                historyFile.toString());

                String output = Files.readString(outputFile);

                assertTrue(output.contains("Beta"));
                assertFalse(output.contains("Alpha"));
        }

        @Test
        public void testAllSongsPlayedWritesExhaustedMessage()
                        throws IOException {

                Path playlistFile = createPlaylistFile("Alpha", "Beta");
                Path outputFile = tempDirectory.resolve("nextsong.csv");
                Path historyFile = tempDirectory.resolve("history.txt");

                Files.write(
                                historyFile,
                                List.of("Alpha", "Beta"));

                NextSongGenerator.run(
                                playlistFile.toString(),
                                outputFile.toString(),
                                historyFile.toString());

                String output = Files.readString(outputFile);

                assertTrue(output.contains(
                                "All songs in this playlist have already been played."));
        }

        @Test
        public void testEmptyPlaylistThrows() throws IOException {

                Path playlistFile = tempDirectory.resolve("empty_playlist.csv");
                Path outputFile = tempDirectory.resolve("nextsong.csv");

                Files.writeString(playlistFile, "");

                assertThrows(
                                IllegalArgumentException.class,
                                () -> NextSongGenerator.run(
                                                playlistFile.toString(),
                                                outputFile.toString()));
        }

        private Path createPlaylistFile(String... songs) throws IOException {

                Path playlistFile = tempDirectory.resolve("playlist.csv");

                Files.write(playlistFile, List.of(songs));

                return playlistFile;
        }

        private boolean containsAnySong(String output) {

                return output.contains("November Rain")
                                || output.contains("Hotel California")
                                || output.contains("Sweet Child O' Mine");
        }
}