import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class DispatchTest {

        @TempDir
        Path tempDirectory;

        @Test
        public void testNextModeRunsThroughProjectDispatcher()
                        throws IOException {

                Path playlistFile = tempDirectory.resolve("playlist.csv");
                Path outputFile = tempDirectory.resolve("nextsong.csv");

                Files.write(
                                playlistFile,
                                List.of(
                                                "November Rain",
                                                "Hotel California",
                                                "Sweet Child O' Mine"));

                Cs214Project.run(new String[] {
                                playlistFile.toString(),
                                outputFile.toString(),
                                "-next"
                });

                assertTrue(Files.exists(outputFile));
                assertTrue(Files.readString(outputFile).trim().length() > 0);
        }

        @Test
        public void testNextModeWithHistoryRunsThroughProjectDispatcher()
                        throws IOException {

                Path playlistFile = tempDirectory.resolve("playlist.csv");
                Path outputFile = tempDirectory.resolve("nextsong.csv");
                Path historyFile = tempDirectory.resolve("history.txt");

                Files.write(
                                playlistFile,
                                List.of("Alpha", "Beta"));

                Files.writeString(historyFile, "Alpha" + System.lineSeparator());

                Cs214Project.run(new String[] {
                                playlistFile.toString(),
                                outputFile.toString(),
                                "-next",
                                historyFile.toString()
                });

                assertTrue(Files.exists(outputFile));
                assertTrue(Files.readString(outputFile).contains("Beta"));
        }

        @Test
        public void testLyricsModeRunsThroughProjectDispatcher()
                        throws IOException {

                Path inputFile = tempDirectory.resolve("lyrics.csv");
                Path outputFile = tempDirectory.resolve("lyrics.txt");

                Files.write(
                                inputFile,
                                List.of("Known Song,Known Artist,user1,5"));

                Cs214Project.run(new String[] {
                                inputFile.toString(),
                                outputFile.toString(),
                                "-lyrics",
                                "Missing Song"
                });

                assertTrue(Files.exists(outputFile));
                assertTrue(Files.readString(outputFile).contains(
                                "Lyrics not found: song not in database"));
        }

        @Test
        public void testLyricsModeRejectsWrongArgumentCount()
                        throws IOException {

                Path inputFile = tempDirectory.resolve("lyrics.csv");
                Path outputFile = tempDirectory.resolve("lyrics.txt");

                Files.write(
                                inputFile,
                                List.of("Known Song,Known Artist,user1,5"));

                assertThrows(
                                IllegalArgumentException.class,
                                () -> Cs214Project.run(new String[] {
                                                inputFile.toString(),
                                                outputFile.toString(),
                                                "-lyrics"
                                }));
        }

        @Test
        public void testNextModeRejectsWrongArgumentCount()
                        throws IOException {

                Path playlistFile = tempDirectory.resolve("playlist.csv");
                Path outputFile = tempDirectory.resolve("nextsong.csv");

                Files.write(
                                playlistFile,
                                List.of("Alpha", "Beta"));

                assertThrows(
                                IllegalArgumentException.class,
                                () -> Cs214Project.run(new String[] {
                                                playlistFile.toString(),
                                                outputFile.toString(),
                                                "-next",
                                                "history.txt",
                                                "extra"
                                }));
        }
}