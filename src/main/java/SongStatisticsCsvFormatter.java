import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Formats song statistics as CSV output lines.
 *
 * This class creates the PA1 song statistics output, including the required
 * header and lexicographic song ordering.
 *
 * @author Shawn Ellinwood
 */

public class SongStatisticsCsvFormatter {

        /**
         * Formats song statistics into CSV lines.
         *
         * @param statisticsBySong a map of song names to their rating statistics
         * @return formatted CSV output lines
         */

        public static List<String> format(
                        Map<String, SongStatistics> statisticsBySong) {

                List<String> songs = new ArrayList<>(statisticsBySong.keySet());

                Collections.sort(songs);

                List<String> outputLines = new ArrayList<>();

                outputLines.add(
                                "song,number of ratings,mean,standard deviation");

                for (String song : songs) {

                        SongStatistics songStatistics = statisticsBySong.get(song);

                        outputLines.add(
                                        String.join(",",
                                                        song,
                                                        String.valueOf(
                                                                        songStatistics.getRatingCount()),
                                                        String.valueOf(
                                                                        songStatistics.getMean()),
                                                        String.valueOf(
                                                                        songStatistics
                                                                                        .getPopulationStandardDeviation())));
                }

                return outputLines;
        }
}