import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

/**
 * Handles CSV file input and output for the project.
 *
 * <p>
 * This class centralizes file reading, Apache Commons CSV parsing,
 * and file writing so parsing logic is not duplicated across the project.
 * </p>
 *
 * @author Shawn Ellinwood
 */

public class CsvIO {

    /**
     * Reads all lines from a CSV file.
     *
     * @param filename the CSV file to read
     * @return the lines from the file
     * @throws IllegalArgumentException if the file is not a CSV file
     *                                  or cannot be read
     */

    public static List<String> readAllLines(String filename) {

        validateCsvFile(filename);

        try {
            return Files.readAllLines(Path.of(filename));
        } catch (IOException e) {
            throw new IllegalArgumentException("Error reading file");
        }
    }

    /**
     * Reads a CSV file and returns parsed Apache Commons CSV records.
     *
     * @param filename the CSV file to parse
     * @return the parsed CSV records
     * @throws IllegalArgumentException if the file is not a CSV file
     *                                  or cannot be read
     */

    public static List<CSVRecord> readRecords(String filename) {

        validateCsvFile(filename);

        try {
            CSVParser parser = CSVParser.parse(
                    Path.of(filename),
                    StandardCharsets.UTF_8,
                    CSVFormat.DEFAULT);

            return parser.getRecords();
        } catch (IOException e) {
            throw new IllegalArgumentException("Error reading file");
        }
    }

    /**
     * Parses CSV records from already-loaded lines.
     *
     * @param lines the CSV lines to parse
     * @return the parsed CSV records
     * @throws IllegalArgumentException if the lines cannot be parsed
     */

    public static List<CSVRecord> readRecordsFromLines(List<String> lines) {

        try {
            String csvContent = String.join(System.lineSeparator(), lines);

            CSVParser parser = CSVParser.parse(
                    csvContent,
                    CSVFormat.DEFAULT);

            return parser.getRecords();
        } catch (IOException e) {
            throw new IllegalArgumentException("Error reading file");
        }
    }

    private static void validateCsvFile(String filename) {
        if (!filename.endsWith(".csv")) {
            throw new IllegalArgumentException("Input file must be CSV");
        }
    }

    /**
     * Writes lines to an output file.
     *
     * @param filename the output file to write
     * @param lines    the lines to write
     * @throws IllegalArgumentException if the file cannot be written
     */

    public static void writeLines(String filename, List<String> lines) {
        try {
            Files.write(Path.of(filename), lines);
        } catch (IOException e) {
            throw new IllegalArgumentException("Error writing file");
        }
    }
}