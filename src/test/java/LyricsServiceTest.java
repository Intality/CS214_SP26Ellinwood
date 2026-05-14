import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests lyrics lookup validation paths without depending on the external API.
 */

public class LyricsServiceTest {

        @TempDir
        Path tempDirectory;

        @Test
        public void testSongNotInDatabaseWritesMessage() throws IOException {

                Path inputFile = createLyricsDataset(
                                "Known Song,Known Artist,user1,5");
                Path outputFile = tempDirectory.resolve("lyrics.txt");

                LyricsService.LyricsRequest request = createRequest(
                                inputFile,
                                outputFile);

                request.setSong("Missing Song");
                request.setRequestedArtist(null);

                LyricsService.runWithDisambiguation(request);

                String output = Files.readString(outputFile);

                assertTrue(output.contains(
                                "Lyrics not found: song not in database"));
        }

        @Test
        public void testMultipleArtistsRequiresArtist() throws IOException {

                Path inputFile = createLyricsDataset(
                                "Hurt,Johnny Cash,user1,5",
                                "Hurt,Nine Inch Nails,user2,4");
                Path outputFile = tempDirectory.resolve("lyrics.txt");

                LyricsService.LyricsRequest request = createRequest(
                                inputFile,
                                outputFile);

                request.setSong("Hurt");
                request.setRequestedArtist(null);

                LyricsService.runWithDisambiguation(request);

                String output = Files.readString(outputFile);

                assertTrue(output.contains("multiple artists found"));
                assertTrue(output.contains("Johnny Cash"));
                assertTrue(output.contains("Nine Inch Nails"));
        }

        @Test
        public void testRequestedArtistNotFoundWritesMessage()
                        throws IOException {

                Path inputFile = createLyricsDataset(
                                "Hurt,Johnny Cash,user1,5",
                                "Hurt,Nine Inch Nails,user2,4");
                Path outputFile = tempDirectory.resolve("lyrics.txt");

                LyricsService.LyricsRequest request = createRequest(
                                inputFile,
                                outputFile);

                request.setSong("Hurt");
                request.setRequestedArtist("Wrong Artist");

                LyricsService.runWithDisambiguation(request);

                String output = Files.readString(outputFile);

                assertTrue(output.contains(
                                "Error: artist not found for given song"));
        }

        @Test
        public void testRequestCanStoreBlankArtistAsNullPath()
                        throws IOException {

                Path inputFile = createLyricsDataset(
                                "Unknown Song,Unknown Artist,user1,5");
                Path outputFile = tempDirectory.resolve("lyrics.txt");

                LyricsService.LyricsRequest request = createRequest(
                                inputFile,
                                outputFile);

                request.setSong("Different Song");
                request.setRequestedArtist(null);

                LyricsService.runWithDisambiguation(request);

                String output = Files.readString(outputFile);

                assertTrue(output.contains("Lyrics not found"));
        }

        private LyricsService.LyricsRequest createRequest(
                        Path inputFile,
                        Path outputFile) {

                LyricsService.LyricsRequest request = new LyricsService.LyricsRequest();

                request.setInputFile(inputFile.toString());
                request.setOutputFile(outputFile.toString());

                return request;
        }

        private Path createLyricsDataset(String... lines) throws IOException {

                Path inputFile = tempDirectory.resolve("lyrics_dataset.csv");

                Files.write(inputFile, List.of(lines));

                return inputFile;
        }
}