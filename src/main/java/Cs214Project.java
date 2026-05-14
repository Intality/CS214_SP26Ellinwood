import java.util.Set;

/**
 * Main entry point for the CS214 music recommendation project.
 *
 * This class validates command-line arguments and dispatches the requested
 * mode to the correct feature. It supports the original PA modes as well as
 * final project features such as next-song playback, playback history, and
 * lyrics lookup.
 *
 * @author Shawn Ellinwood
 */

public class Cs214Project {

    private static final Set<String> ANALYSIS_MODES = Set.of("-a", "-analysis");
    private static final Set<String> SIMILARITY_MODES = Set.of("-u", "-similarity");
    private static final Set<String> PREDICTION_MODES = Set.of("-p", "-predict");
    private static final Set<String> RECOMMENDATION_MODES = Set.of("-r", "-recommend");
    private static final Set<String> PLAYLIST_MODES = Set.of("-s", "-playlist");
    private static final Set<String> NEXT_SONG_MODES = Set.of("-n", "-next");
    private static final Set<String> LYRICS_MODES = Set.of("-y", "-lyrics");

    /**
     * Runs the project from the command line.
     *
     * @param args the command-line arguments passed to the program
     */
    public static void main(String[] args) {
        try {
            run(args);
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    /**
     * Validates the command-line arguments and runs the selected project mode.
     *
     * @param args the command-line arguments used to select input, output,
     *             and project mode
     * @throws IllegalArgumentException if the arguments are invalid
     */
    public static void run(String[] args) {

        validateArguments(args);

        String inputFile = args[0];
        String outputFile = args[1];

        if (args.length == 2) {
            writeSongStatistics(inputFile, outputFile);
            return;
        }

        dispatchMode(args, inputFile, outputFile);
    }

    private static void dispatchMode(
            String[] args,
            String inputFile,
            String outputFile) {

        String mode = args[2];

        if (ANALYSIS_MODES.contains(mode)) {
            writeUserAnalysis(inputFile, outputFile);
            return;
        }

        if (SIMILARITY_MODES.contains(mode)) {
            writeSongSimilarity(inputFile, outputFile);
            return;
        }

        if (PREDICTION_MODES.contains(mode)) {
            writePredictions(inputFile, outputFile);
            return;
        }

        if (RECOMMENDATION_MODES.contains(mode)) {
            runRecommendations(args);
            return;
        }

        if (PLAYLIST_MODES.contains(mode)) {
            runPlaylistGeneration(args);
            return;
        }

        if (NEXT_SONG_MODES.contains(mode)) {
            runNextSong(args, inputFile, outputFile);
            return;
        }

        if (LYRICS_MODES.contains(mode)) {
            runLyrics(args);
            return;
        }

        throw new IllegalArgumentException("unsupported argument '" + mode + "'");
    }

    private static void runLyrics(String[] args) {

        if (args.length != 4 && args.length != 5) {
            throw new IllegalArgumentException(
                    "usage: <input.csv> <output.txt> -lyrics <song> [artist]");
        }

        LyricsService.LyricsRequest request = new LyricsService.LyricsRequest();

        request.setInputFile(args[0]);
        request.setOutputFile(args[1]);
        request.setSong(args[3]);
        request.setRequestedArtist((args.length == 5) ? args[4] : null);

        LyricsService.runWithDisambiguation(request);
    }

    private static void runRecommendations(String[] args) {
        try {
            RecommendationEngine.run(args);
        } catch (Exception e) {
            throw new IllegalArgumentException(e.getMessage());
        }
    }

    private static void runPlaylistGeneration(String[] args) {
        try {
            PlaylistGenerator.run(args);
        } catch (Exception e) {
            throw new IllegalArgumentException(e.getMessage());
        }
    }

    private static void runNextSong(
            String[] args,
            String inputFile,
            String outputFile) {

        try {
            if (args.length == 3) {
                NextSongGenerator.run(inputFile, outputFile);
                return;
            }

            if (args.length == 4) {
                NextSongGenerator.run(inputFile, outputFile, args[3]);
                return;
            }

            throw new IllegalArgumentException(
                    "usage: <input.csv> <output.txt> -next [history.txt]");
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage());
        }
    }

    private static void validateArguments(String[] args) {
        if (args.length < 2) {
            throw new IllegalArgumentException("invalid arguments");
        }

        if (!args[0].endsWith(".csv")) {
            throw new IllegalArgumentException("input file must be CSV");
        }
    }

    private static void writeSongStatistics(
            String inputFile,
            String outputFile) {

        CsvIO.writeLines(
                outputFile,
                SongStatisticsCsvFormatter.format(
                        SongStatisticsCalculator.calculate(inputFile)));
    }

    private static void writeUserAnalysis(
            String inputFile,
            String outputFile) {

        CsvIO.writeLines(
                outputFile,
                SongSimilarityCalculator.buildUserAnalysis(inputFile));
    }

    private static void writeSongSimilarity(
            String inputFile,
            String outputFile) {

        CsvIO.writeLines(
                outputFile,
                SongSimilarityCalculator.buildSongSimilarity(inputFile));
    }

    private static void writePredictions(
            String inputFile,
            String outputFile) {

        CsvIO.writeLines(
                outputFile,
                UserPredictionCalculator.buildPredictions(inputFile));
    }
}