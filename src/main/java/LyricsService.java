import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.commons.csv.CSVRecord;

/**
 * Looks up song lyrics through an external lyrics API.
 *
 * The service first validates that the requested song exists in the input
 * dataset. If multiple artists have the same song title, the caller must
 * specify the artist so the program does not guess incorrectly.
 *
 * @author Shawn Ellinwood
 */

public class LyricsService {

    private static final String API_BASE_URL = "https://api.lyrics.ovh/v1/";
    private static final String LYRICS_JSON_KEY = "\"lyrics\":\"";
    private static final String LYRICS_NOT_AVAILABLE = "Lyrics not available.";
    private static final String SONG_NOT_IN_DATABASE = "Lyrics not found: song not in database";
    private static final String ARTIST_NOT_FOUND = "Error: artist not found for given song";
    private static final String FETCH_ERROR = "Error: could not fetch lyrics";

    /**
     * Stores the user input needed for a lyrics lookup.
     */

    public static final class LyricsRequest {

        private String inputFile;
        private String song;
        private String requestedArtist;
        private String outputFile;

        /**
         * Sets the input CSV file.
         *
         * @param inputFile the dataset containing song and artist data
         */

        public void setInputFile(String inputFile) {
            this.inputFile = inputFile;
        }

        /**
         * Sets the song title.
         *
         * @param song the song title to look up
         */

        public void setSong(String song) {
            this.song = song;
        }

        /**
         * Sets the requested artist.
         *
         * @param requestedArtist the artist name, or null if not provided
         */

        public void setRequestedArtist(String requestedArtist) {
            this.requestedArtist = requestedArtist;
        }

        /**
         * Sets the output file.
         *
         * @param outputFile the file where lyrics or an error message is saved
         */

        public void setOutputFile(String outputFile) {
            this.outputFile = outputFile;
        }
    }

    private static final class LyricsOutput {

        private final String artist;
        private final String song;
        private final String lyrics;

        private LyricsOutput(String artist, String song, String lyrics) {
            this.artist = artist;
            this.song = song;
            this.lyrics = lyrics;
        }
    }

    /**
     * Looks up lyrics for a song after validating it against the input dataset.
     *
     * @param request the lyrics lookup request
     */
    
    public static void runWithDisambiguation(LyricsRequest request) {

        List<CSVRecord> records = CsvIO.readRecords(request.inputFile);

        Map<String, String> matches = findSongMatches(records, request.song);

        if (matches.isEmpty()) {
            writeTextFile(request.outputFile, SONG_NOT_IN_DATABASE);
            return;
        }

        if (matches.size() > 1 && request.requestedArtist == null) {
            writeTextFile(
                    request.outputFile,
                    buildMultipleArtistMessage(request.song, matches));
            return;
        }

        String artistToUse = findArtistToUse(
                matches,
                request.requestedArtist,
                request.outputFile);

        if (artistToUse == null) {
            return;
        }

        fetchLyrics(artistToUse, request.song, request.outputFile);
    }

    private static Map<String, String> findSongMatches(
            List<CSVRecord> records,
            String song) {

        Map<String, String> matches = new LinkedHashMap<>();

        for (CSVRecord record : records) {

            String datasetSong = record.get(0).trim();
            String datasetArtist = record.get(1).trim();

            if (datasetSong.equalsIgnoreCase(song)) {
                matches.put(datasetArtist, datasetSong);
            }
        }

        return matches;
    }

    private static String buildMultipleArtistMessage(
            String song,
            Map<String, String> matches) {

        StringBuilder message = new StringBuilder();

        message.append("Error: multiple artists found for '")
                .append(song)
                .append("'. Please specify artist.\n");

        for (String artist : matches.keySet()) {
            message.append("- ").append(artist).append("\n");
        }

        return message.toString();
    }

    private static String findArtistToUse(
            Map<String, String> matches,
            String requestedArtist,
            String outputFile) {

        if (requestedArtist == null) {
            return matches.keySet().iterator().next();
        }

        Optional<String> match = matches.keySet().stream()
                .filter(artist -> artist.equalsIgnoreCase(requestedArtist))
                .findFirst();

        if (match.isEmpty()) {
            writeTextFile(outputFile, ARTIST_NOT_FOUND);
            return null;
        }

        return match.get();
    }

    private static void fetchLyrics(
            String artist,
            String song,
            String outputFile) {

        HttpURLConnection connection = null;

        try {
            String urlString = buildApiUrl(artist, song);

            connection = openConnection(urlString);

            int responseCode = connection.getResponseCode();

            if (responseCode != 200) {
                writeTextFile(outputFile, "Lyrics not found for: " + song);
                return;
            }

            String response = readResponse(connection);
            String lyrics = extractLyrics(response);

            writeLyrics(outputFile, new LyricsOutput(artist, song, lyrics));

        } catch (IOException e) {
            writeTextFile(outputFile, FETCH_ERROR);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static String buildApiUrl(
            String artist,
            String song) {

        // API endpoint format: https://api.lyrics.ovh/v1/{artist}/{song}
        return API_BASE_URL
                + encode(artist) + "/"
                + encode(song);
    }

    private static HttpURLConnection openConnection(
            String urlString) throws IOException {

        java.net.URI uri = java.net.URI.create(urlString);

        HttpURLConnection connection = (HttpURLConnection) uri.toURL().openConnection();

        connection.setRequestMethod("GET");

        return connection;
    }

    private static String readResponse(
            HttpURLConnection connection) throws IOException {

        StringBuilder response = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream()))) {

            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
        }

        return response.toString();
    }

    private static String encode(String text) {

        return URLEncoder
                .encode(text, StandardCharsets.UTF_8)
                .replace("+", "%20");
    }

    private static String extractLyrics(String json) {

        int lyricsStart = json.indexOf(LYRICS_JSON_KEY);

        if (lyricsStart == -1) {
            return LYRICS_NOT_AVAILABLE;
        }

        int lyricsContentStart = lyricsStart + LYRICS_JSON_KEY.length();
        int lyricsContentEnd = json.lastIndexOf("\"");

        if (lyricsContentEnd <= lyricsContentStart) {
            return LYRICS_NOT_AVAILABLE;
        }

        String lyrics = json.substring(lyricsContentStart, lyricsContentEnd);

        return lyrics.replace("\\n", "\n");
    }

    private static void writeLyrics(
            String file,
            LyricsOutput lyricsOutput) throws IOException {

        String content = "Song: " + lyricsOutput.song + "\n"
                + "Artist: " + lyricsOutput.artist + "\n\n"
                + lyricsOutput.lyrics;

        writeTextFile(file, content);
    }

    private static void writeTextFile(
            String file,
            String content) {

        try {
            Files.writeString(Path.of(file), content);
        } catch (IOException e) {
            throw new IllegalArgumentException("Error writing file");
        }
    }
}