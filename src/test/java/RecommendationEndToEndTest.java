import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class RecommendationEndToEndTest {

    private static final Path TEST_OUTPUT_DIRECTORY = Path.of("build", "test-output");

    @Test
    public void testFullRecommendationPipelineStrict() throws Exception {

        Files.createDirectories(TEST_OUTPUT_DIRECTORY);

        Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("test-full.csv");

        RecommendationEngine.run(new String[] {
                "database/files/file3.csv",
                outputPath.toString(),
                "-r",
                "song3",
                "song5"
        });

        List<String> lines = Files.readAllLines(outputPath);

        assertTrue(lines.size() > 1);
    }

    @Test
    public void testOutputNeverContainsDuplicateRows() throws Exception {

        Files.createDirectories(TEST_OUTPUT_DIRECTORY);

        Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("test-dup.csv");

        RecommendationEngine.run(new String[] {
                "database/files/file3.csv",
                outputPath.toString(),
                "-r",
                "song3",
                "song5"
        });

        List<String> lines = Files.readAllLines(outputPath);
        Set<String> unique = new HashSet<>(lines);

        assertEquals(unique.size(), lines.size());
    }

    @Test
    public void testNoNaNInFinalOutput() throws Exception {

        Files.createDirectories(TEST_OUTPUT_DIRECTORY);

        Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("test-nan.csv");

        RecommendationEngine.run(new String[] {
                "database/files/file3.csv",
                outputPath.toString(),
                "-r",
                "song3",
                "song5"
        });

        List<String> lines = Files.readAllLines(outputPath);

        for (String line : lines) {
            assertFalse(line.contains("NaN"));
        }
    }
}