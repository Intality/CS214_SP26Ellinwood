import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.csv.CSVRecord;

/**
 * Generates the next song to be played from an input song list.
 *
 * This class reads songs from the input CSV file, shuffles them using
 * Fisher-Yates, and writes only the next song result to the output file.
 * It can also use a playback history file to avoid repeating songs.
 *
 * @author Shawn Ellinwood
 */

public class NextSongGenerator {

    private static final String NEXT_SONG_MESSAGE = "The next song to be played is:";
    private static final String ALL_SONGS_PLAYED_MESSAGE = "All songs in this playlist have already been played.";

    /**
     * Selects the next song to be played without playback history.
     *
     * @param inputPlaylistFile the CSV file containing songs
     * @param outputFile        the file where the next song result is written
     */

    public static void run(
            String inputPlaylistFile,
            String outputFile) {

        List<String> playlist = readPlaylist(inputPlaylistFile);

        if (playlist.isEmpty()) {
            throw new IllegalArgumentException("playlist is empty");
        }

        String nextSong = selectNextSong(playlist);

        writeNextSong(outputFile, nextSong);
    }

    /**
     * Selects the next song while avoiding songs already in the history file.
     *
     * @param inputPlaylistFile the CSV file containing songs
     * @param outputFile        the file where the next song result is written
     * @param historyFile       the file used to track previously played songs
     */

    public static void run(
            String inputPlaylistFile,
            String outputFile,
            String historyFile) {

        List<String> playlist = readPlaylist(inputPlaylistFile);

        if (playlist.isEmpty()) {
            throw new IllegalArgumentException("playlist is empty");
        }

        Set<String> playedSongs = readPlayedSongs(historyFile);

        List<String> availableSongs = removePlayedSongs(playlist, playedSongs);

        if (availableSongs.isEmpty()) {
            CsvIO.writeLines(outputFile, List.of(ALL_SONGS_PLAYED_MESSAGE));
            return;
        }

        String nextSong = selectNextSong(availableSongs);

        writeNextSong(outputFile, nextSong);
        addSongToHistory(historyFile, nextSong);
    }

    private static List<String> readPlaylist(String inputPlaylistFile) {

        List<CSVRecord> records = CsvIO.readRecords(inputPlaylistFile);
        List<String> playlist = new ArrayList<>();

        for (CSVRecord record : records) {
            String song = record.get(0).trim();

            if (!song.isEmpty() && !playlist.contains(song)) {
                playlist.add(song);
            }
        }

        return playlist;
    }

    private static String selectNextSong(List<String> playlist) {

        List<String> shuffled = FisherYatesShuffle.shuffle(playlist);

        return shuffled.get(0);
    }

    private static Set<String> readPlayedSongs(String historyFile) {

        Path historyPath = Path.of(historyFile);

        if (!Files.exists(historyPath)) {
            return new HashSet<>();
        }

        try {
            return new HashSet<>(Files.readAllLines(historyPath));
        } catch (IOException e) {
            throw new IllegalArgumentException("Error reading history file");
        }
    }

    private static List<String> removePlayedSongs(
            List<String> playlist,
            Set<String> playedSongs) {

        List<String> availableSongs = new ArrayList<>();

        for (String song : playlist) {
            if (!playedSongs.contains(song)) {
                availableSongs.add(song);
            }
        }

        return availableSongs;
    }

    private static void writeNextSong(
            String outputFile,
            String nextSong) {

        CsvIO.writeLines(outputFile, List.of(
                NEXT_SONG_MESSAGE,
                "",
                nextSong));
    }

    private static void addSongToHistory(
            String historyFile,
            String nextSong) {

        Path historyPath = Path.of(historyFile);

        try {
            createParentDirectory(historyPath);

            Files.write(
                    historyPath,
                    List.of(nextSong),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new IllegalArgumentException("Error writing history file");
        }
    }

    private static void createParentDirectory(Path filePath)
            throws IOException {

        Path parent = filePath.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }
    }
}