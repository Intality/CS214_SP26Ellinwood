import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class CsvIOTest {

    private static final Path TEST_OUTPUT_DIRECTORY = Path.of("build", "test-output");

    @Test
    public void testReadAllLinesWorks() {
        List<String> lines = CsvIO.readAllLines("database/files/file1.csv");
        assertFalse(lines.isEmpty());
    }

    @Test
    public void testWriteLinesCreatesFile() throws Exception {
        Files.createDirectories(TEST_OUTPUT_DIRECTORY);

        Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("test-csvio.csv");

        CsvIO.writeLines(outputPath.toString(), List.of("a,b,c"));

        assertTrue(Files.exists(outputPath));
        assertEquals(List.of("a,b,c"), Files.readAllLines(outputPath));
    }

    @Test
    public void testInvalidExtensionThrows() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> CsvIO.readAllLines("file.txt"));

        assertEquals("Input file must be CSV", exception.getMessage());
    }
}