import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * Browser-based dashboard for the final project music features.
 *
 * This server exposes a small local web interface that connects to the
 * existing PA and final project logic.
 *
 * @author Shawn Ellinwood
 */

public class MusicWebServer {

    private static final int PORT = 8080;

    private static final String HTML = "text/html; charset=UTF-8";
    private static final String CSS = "text/css; charset=UTF-8";
    private static final String JAVASCRIPT = "application/javascript; charset=UTF-8";
    private static final String TEXT = "text/plain; charset=UTF-8";

    private static final class WebResponse {

        private final byte[] bytes;
        private final int statusCode;
        private final String contentType;

        private WebResponse(byte[] bytes, int statusCode, String contentType) {
            this.bytes = bytes;
            this.statusCode = statusCode;
            this.contentType = contentType;
        }
    }

    /**
     * Starts the local web server.
     *
     * @param args command-line arguments, not used
     * @throws IOException if the server cannot start
     */

    public static void main(String[] args) throws IOException {

        HttpServer server = createServer(PORT);

        server.start();

        System.out.println(
                "Music web app running at http://localhost:" + PORT);
    }

    /**
     * Creates the web server and registers all web routes.
     *
     * This method exists so tests can start the server on a random port
     * without calling main and blocking port 8080.
     *
     * @param port the port to use, or 0 for a random available port
     * @return the configured web server
     * @throws IOException if the server cannot be created
     */
    
    static HttpServer createServer(int port) throws IOException {

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/", MusicWebServer::handleHome);
        server.createContext("/web/", MusicWebServer::handleWebResource);

        server.createContext("/api/playlist", MusicWebServer::handlePlaylist);
        server.createContext("/api/next", MusicWebServer::handleNextSong);
        server.createContext("/api/lyrics", MusicWebServer::handleLyrics);
        server.createContext(
                "/api/clear-history",
                MusicWebServer::handleClearHistory);
        server.createContext("/api/pa", MusicWebServer::handlePaMode);

        server.setExecutor(null);

        return server;
    }

    private static void handleHome(HttpExchange exchange) throws IOException {

        if (!"GET".equals(exchange.getRequestMethod())) {
            sendText(exchange, "Method not allowed", 405);
            return;
        }

        String path = exchange.getRequestURI().getPath();

        if (!"/".equals(path)) {
            sendText(exchange, "Resource not found: " + path, 404);
            return;
        }

        sendResource(exchange, "web/index.html", HTML);
    }

    private static void handleWebResource(HttpExchange exchange)
            throws IOException {

        if (!"GET".equals(exchange.getRequestMethod())) {
            sendText(exchange, "Method not allowed", 405);
            return;
        }

        String path = exchange.getRequestURI().getPath();

        if (path.startsWith("/")) {
            path = path.substring(1);
        }

        sendResource(exchange, path, contentTypeFor(path));
    }

    private static void handlePlaylist(HttpExchange exchange)
            throws IOException {

        if (!isPost(exchange)) {
            sendText(exchange, "Method not allowed", 405);
            return;
        }

        try {
            Map<String, String> form = readForm(exchange);

            String inputFile = form.get("inputFile");
            String outputFile = form.get("outputFile");
            String clusters = form.get("clusters");
            String seeds = form.get("seeds");

            createParentDirectory(outputFile);

            List<String> args = new ArrayList<>();

            args.add(inputFile);
            args.add(outputFile);
            args.add("-playlist");
            args.add(clusters);
            args.addAll(splitCsvArguments(seeds));

            PlaylistGenerator.run(args.toArray(String[]::new));

            sendText(exchange, Files.readString(Path.of(outputFile)), 200);

        } catch (IOException exception) {
            sendText(exchange, "Error: " + exception.getMessage(), 500);
        }
    }

    private static void handleNextSong(HttpExchange exchange)
            throws IOException {

        if (!isPost(exchange)) {
            sendText(exchange, "Method not allowed", 405);
            return;
        }

        try {
            Map<String, String> form = readForm(exchange);

            String playlistFile = form.get("playlistFile");
            String outputFile = form.get("outputFile");
            String historyFile = form.get("historyFile");

            createParentDirectory(outputFile);

            if (isBlank(historyFile)) {
                NextSongGenerator.run(playlistFile, outputFile);
            } else {
                createParentDirectory(historyFile);
                NextSongGenerator.run(playlistFile, outputFile, historyFile);
            }

            sendText(
                    exchange,
                    buildNextSongResponse(outputFile, historyFile),
                    200);

        } catch (IOException exception) {
            sendText(exchange, "Error: " + exception.getMessage(), 500);
        }
    }

    private static void handleLyrics(HttpExchange exchange)
            throws IOException {

        if (!isPost(exchange)) {
            sendText(exchange, "Method not allowed", 405);
            return;
        }

        try {
            Map<String, String> form = readForm(exchange);

            String inputFile = form.get("inputFile");
            String outputFile = form.get("outputFile");
            String song = form.get("song");
            String artist = form.get("artist");

            if (isBlank(artist)) {
                artist = null;
            }

            createParentDirectory(outputFile);

            LyricsService.LyricsRequest request = new LyricsService.LyricsRequest();

            request.setInputFile(inputFile);
            request.setSong(song);
            request.setRequestedArtist(artist);
            request.setOutputFile(outputFile);

            LyricsService.runWithDisambiguation(request);

            sendText(exchange, Files.readString(Path.of(outputFile)), 200);

        } catch (IOException exception) {
            sendText(exchange, "Error: " + exception.getMessage(), 500);
        }
    }

    private static void handleClearHistory(HttpExchange exchange)
            throws IOException {

        if (!isPost(exchange)) {
            sendText(exchange, "Method not allowed", 405);
            return;
        }

        try {
            Map<String, String> form = readForm(exchange);

            String historyFile = form.get("historyFile");

            if (!isBlank(historyFile)) {
                Files.deleteIfExists(Path.of(historyFile));
            }

            sendText(exchange, "Playback history cleared.", 200);

        } catch (IOException exception) {
            sendText(exchange, "Error: " + exception.getMessage(), 500);
        }
    }

    private static void handlePaMode(HttpExchange exchange)
            throws IOException {

        if (!isPost(exchange)) {
            sendText(exchange, "Method not allowed", 405);
            return;
        }

        try {
            Map<String, String> form = readForm(exchange);

            String inputFile = form.get("inputFile");
            String outputFile = form.get("outputFile");
            String mode = form.get("mode");
            String extraArgs = form.get("extraArgs");

            createParentDirectory(outputFile);

            List<String> args = new ArrayList<>();

            args.add(inputFile);
            args.add(outputFile);

            if (!isBlank(mode)) {
                args.add(mode);
            }

            args.addAll(splitCsvArguments(extraArgs));

            Cs214Project.run(args.toArray(String[]::new));

            sendText(exchange, Files.readString(Path.of(outputFile)), 200);

        } catch (IOException exception) {
            sendText(exchange, "Error: " + exception.getMessage(), 500);
        }
    }

    private static String buildNextSongResponse(
            String outputFile,
            String historyFile) throws IOException {

        StringBuilder result = new StringBuilder();

        result.append(Files.readString(Path.of(outputFile)));

        if (!isBlank(historyFile) && Files.exists(Path.of(historyFile))) {
            result.append(System.lineSeparator())
                    .append(System.lineSeparator())
                    .append("Playback history:")
                    .append(System.lineSeparator())
                    .append(Files.readString(Path.of(historyFile)));
        }

        return result.toString();
    }

    private static List<String> splitCsvArguments(String text) {

        List<String> args = new ArrayList<>();

        if (isBlank(text)) {
            return args;
        }

        for (String value : text.split(",")) {
            String trimmed = value.trim();

            if (!trimmed.isEmpty()) {
                args.add(trimmed);
            }
        }

        return args;
    }

    private static boolean isPost(HttpExchange exchange) {
        return "POST".equals(exchange.getRequestMethod());
    }

    private static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    private static Map<String, String> readForm(HttpExchange exchange)
            throws IOException {

        String body = new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8);

        Map<String, String> form = new HashMap<>();

        if (body.isEmpty()) {
            return form;
        }

        for (String pair : body.split("&")) {

            String[] keyValue = pair.split("=", 2);

            String key = decode(keyValue[0]);
            String value = keyValue.length > 1
                    ? decode(keyValue[1])
                    : "";

            form.put(key, value);
        }

        return form;
    }

    private static String decode(String text) {
        return URLDecoder.decode(text, StandardCharsets.UTF_8);
    }

    private static void createParentDirectory(String filename)
            throws IOException {

        Path parent = Path.of(filename).getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }
    }

    private static String contentTypeFor(String path) {

        if (path.endsWith(".css")) {
            return CSS;
        }

        if (path.endsWith(".js")) {
            return JAVASCRIPT;
        }

        if (path.endsWith(".html")) {
            return HTML;
        }

        return TEXT;
    }

    private static void sendResource(
            HttpExchange exchange,
            String resourcePath,
            String contentType) throws IOException {

        try (InputStream stream = MusicWebServer.class
                .getClassLoader()
                .getResourceAsStream(resourcePath)) {

            if (stream == null) {
                sendText(exchange, "Resource not found: " + resourcePath, 404);
                return;
            }

            sendBytes(
                    exchange,
                    new WebResponse(stream.readAllBytes(), 200, contentType));
        }
    }

    private static void sendText(
            HttpExchange exchange,
            String response,
            int statusCode) throws IOException {

        sendBytes(
                exchange,
                new WebResponse(
                        response.getBytes(StandardCharsets.UTF_8),
                        statusCode,
                        TEXT));
    }

    private static void sendBytes(
            HttpExchange exchange,
            WebResponse response) throws IOException {

        exchange.getResponseHeaders().set(
                "Content-Type",
                response.contentType);
        exchange.sendResponseHeaders(
                response.statusCode,
                response.bytes.length);

        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(response.bytes);
        }
    }
}