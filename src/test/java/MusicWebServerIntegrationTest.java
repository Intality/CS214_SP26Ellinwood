import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.sun.net.httpserver.HttpServer;

public class MusicWebServerIntegrationTest {

        @TempDir
        Path tempDirectory;

        private HttpServer server;
        private HttpClient client;
        private String baseUrl;

        @BeforeEach
        public void startServer() throws IOException {

                server = MusicWebServer.createServer(0);
                server.start();

                client = HttpClient.newHttpClient();
                baseUrl = "http://localhost:" + server.getAddress().getPort();
        }

        @AfterEach
        public void stopServer() {

                if (server != null) {
                        server.stop(0);
                }
        }

        @Test
        public void testHomePageLoads() throws Exception {

                HttpResponse<String> response = get("/");

                assertEquals(200, response.statusCode());
                assertTrue(response.body().contains("Music Recommendation Dashboard"));
        }

        @Test
        public void testUnknownHomePathReturnsNotFound() throws Exception {

                HttpResponse<String> response = get("/missing");

                assertEquals(404, response.statusCode());
                assertTrue(response.body().contains("Resource not found"));
        }

        @Test
        public void testCssResourceLoads() throws Exception {

                HttpResponse<String> response = get("/web/styles.css");

                assertEquals(200, response.statusCode());
                assertTrue(response.body().contains(":root"));
                assertTrue(response.headers()
                                .firstValue("Content-Type")
                                .orElse("")
                                .contains("text/css"));
        }

        @Test
        public void testJavascriptResourceLoads() throws Exception {

                HttpResponse<String> response = get("/web/app.js");

                assertEquals(200, response.statusCode());
                assertTrue(response.body().contains("postForm"));
                assertTrue(response.headers()
                                .firstValue("Content-Type")
                                .orElse("")
                                .contains("application/javascript"));
        }

        @Test
        public void testMissingWebResourceReturnsNotFound() throws Exception {

                HttpResponse<String> response = get("/web/missing.css");

                assertEquals(404, response.statusCode());
                assertTrue(response.body().contains("Resource not found"));
        }

        @Test
        public void testNextSongRejectsGet() throws Exception {

                HttpResponse<String> response = get("/api/next");

                assertEquals(405, response.statusCode());
                assertTrue(response.body().contains("Method not allowed"));
        }

        @Test
        public void testNextSongRunsWithoutHistory() throws Exception {

                Path playlistFile = tempDirectory.resolve("playlist.csv");
                Path outputFile = tempDirectory.resolve("nextsong.csv");

                Files.write(
                                playlistFile,
                                List.of("November Rain", "Hotel California"));

                HttpResponse<String> response = post(
                                "/api/next",
                                formData(
                                                "playlistFile", playlistFile.toString(),
                                                "outputFile", outputFile.toString(),
                                                "historyFile", ""));

                assertEquals(200, response.statusCode());
                assertTrue(Files.exists(outputFile));
                assertFalse(response.body().trim().isEmpty());
        }

        @Test
        public void testNextSongRunsWithHistory() throws Exception {

                Path playlistFile = tempDirectory.resolve("playlist.csv");
                Path outputFile = tempDirectory.resolve("nextsong.csv");
                Path historyFile = tempDirectory.resolve("history.txt");

                Files.write(
                                playlistFile,
                                List.of("Alpha", "Beta"));

                Files.writeString(historyFile, "Alpha" + System.lineSeparator());

                HttpResponse<String> response = post(
                                "/api/next",
                                formData(
                                                "playlistFile", playlistFile.toString(),
                                                "outputFile", outputFile.toString(),
                                                "historyFile", historyFile.toString()));

                assertEquals(200, response.statusCode());
                assertTrue(Files.exists(outputFile));
                assertTrue(response.body().contains("Beta"));
                assertTrue(response.body().contains("Playback history"));
        }

        @Test
        public void testClearHistoryDeletesFile() throws Exception {

                Path historyFile = tempDirectory.resolve("history.txt");

                Files.writeString(historyFile, "Alpha");

                HttpResponse<String> response = post(
                                "/api/clear-history",
                                formData("historyFile", historyFile.toString()));

                assertEquals(200, response.statusCode());
                assertFalse(Files.exists(historyFile));
                assertTrue(response.body().contains("Playback history cleared."));
        }

        @Test
        public void testClearHistoryRejectsGet() throws Exception {

                HttpResponse<String> response = get("/api/clear-history");

                assertEquals(405, response.statusCode());
                assertTrue(response.body().contains("Method not allowed"));
        }

        @Test
        public void testLyricsWritesSongNotFoundMessage() throws Exception {

                Path inputFile = tempDirectory.resolve("lyrics.csv");
                Path outputFile = tempDirectory.resolve("lyrics.txt");

                Files.write(
                                inputFile,
                                List.of("Known Song,Known Artist,user1,5"));

                HttpResponse<String> response = post(
                                "/api/lyrics",
                                formData(
                                                "inputFile", inputFile.toString(),
                                                "outputFile", outputFile.toString(),
                                                "song", "Missing Song",
                                                "artist", ""));

                assertEquals(200, response.statusCode());
                assertTrue(Files.exists(outputFile));
                assertTrue(response.body().contains(
                                "Lyrics not found: song not in database"));
        }

        @Test
        public void testLyricsHandlesMultipleArtists() throws Exception {

                Path inputFile = tempDirectory.resolve("lyrics.csv");
                Path outputFile = tempDirectory.resolve("lyrics.txt");

                Files.write(
                                inputFile,
                                List.of(
                                                "Hurt,Johnny Cash,user1,5",
                                                "Hurt,Nine Inch Nails,user2,4"));

                HttpResponse<String> response = post(
                                "/api/lyrics",
                                formData(
                                                "inputFile", inputFile.toString(),
                                                "outputFile", outputFile.toString(),
                                                "song", "Hurt",
                                                "artist", ""));

                assertEquals(200, response.statusCode());
                assertTrue(response.body().contains("multiple artists found"));
                assertTrue(response.body().contains("Johnny Cash"));
                assertTrue(response.body().contains("Nine Inch Nails"));
        }

        @Test
        public void testLyricsHandlesWrongArtist() throws Exception {

                Path inputFile = tempDirectory.resolve("lyrics.csv");
                Path outputFile = tempDirectory.resolve("lyrics.txt");

                Files.write(
                                inputFile,
                                List.of(
                                                "Hurt,Johnny Cash,user1,5",
                                                "Hurt,Nine Inch Nails,user2,4"));

                HttpResponse<String> response = post(
                                "/api/lyrics",
                                formData(
                                                "inputFile", inputFile.toString(),
                                                "outputFile", outputFile.toString(),
                                                "song", "Hurt",
                                                "artist", "Wrong Artist"));

                assertEquals(200, response.statusCode());
                assertTrue(response.body().contains(
                                "Error: artist not found for given song"));
        }

        @Test
        public void testLyricsRejectsGet() throws Exception {

                HttpResponse<String> response = get("/api/lyrics");

                assertEquals(405, response.statusCode());
                assertTrue(response.body().contains("Method not allowed"));
        }

        @Test
        public void testPaModeRunsSongStatistics() throws Exception {

                Path inputFile = tempDirectory.resolve("ratings.csv");
                Path outputFile = tempDirectory.resolve("pa1.csv");

                Files.write(
                                inputFile,
                                List.of(
                                                "song1,user1,5",
                                                "song1,user2,3",
                                                "song2,user1,4",
                                                "song2,user2,2"));

                HttpResponse<String> response = post(
                                "/api/pa",
                                formData(
                                                "inputFile", inputFile.toString(),
                                                "outputFile", outputFile.toString(),
                                                "mode", "",
                                                "extraArgs", ""));

                assertEquals(200, response.statusCode());
                assertTrue(Files.exists(outputFile));
                assertTrue(response.body().contains(
                                "song,number of ratings,mean,standard deviation"));
        }

        @Test
        public void testPaModeRunsNextModeWithExtraArgs() throws Exception {

                Path playlistFile = tempDirectory.resolve("playlist.csv");
                Path outputFile = tempDirectory.resolve("nextsong.csv");
                Path historyFile = tempDirectory.resolve("history.txt");

                Files.write(
                                playlistFile,
                                List.of("Alpha", "Beta"));

                Files.writeString(historyFile, "Alpha" + System.lineSeparator());

                HttpResponse<String> response = post(
                                "/api/pa",
                                formData(
                                                "inputFile", playlistFile.toString(),
                                                "outputFile", outputFile.toString(),
                                                "mode", "-next",
                                                "extraArgs", historyFile.toString()));

                assertEquals(200, response.statusCode());
                assertTrue(response.body().contains("Beta"));
        }

        @Test
        public void testPaModeRejectsGet() throws Exception {

                HttpResponse<String> response = get("/api/pa");

                assertEquals(405, response.statusCode());
                assertTrue(response.body().contains("Method not allowed"));
        }

        @Test
        public void testPlaylistRejectsGet() throws Exception {

                HttpResponse<String> response = get("/api/playlist");

                assertEquals(405, response.statusCode());
                assertTrue(response.body().contains("Method not allowed"));
        }

        private HttpResponse<String> get(String path) throws Exception {

                HttpRequest request = HttpRequest.newBuilder()
                                .uri(URI.create(baseUrl + path))
                                .GET()
                                .build();

                return client.send(
                                request,
                                HttpResponse.BodyHandlers.ofString());
        }

        private HttpResponse<String> post(
                        String path,
                        String body) throws Exception {

                HttpRequest request = HttpRequest.newBuilder()
                                .uri(URI.create(baseUrl + path))
                                .header(
                                                "Content-Type",
                                                "application/x-www-form-urlencoded")
                                .POST(HttpRequest.BodyPublishers.ofString(body))
                                .build();

                return client.send(
                                request,
                                HttpResponse.BodyHandlers.ofString());
        }

        private String formData(String... keysAndValues) {

                StringBuilder form = new StringBuilder();

                for (int index = 0; index < keysAndValues.length; index += 2) {
                        if (index > 0) {
                                form.append("&");
                        }

                        form.append(encode(keysAndValues[index]))
                                        .append("=")
                                        .append(encode(keysAndValues[index + 1]));
                }

                return form.toString();
        }

        private String encode(String text) {
                return URLEncoder.encode(
                                text == null ? "" : text,
                                StandardCharsets.UTF_8);
        }
}