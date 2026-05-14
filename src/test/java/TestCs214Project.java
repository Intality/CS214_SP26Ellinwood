import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TestCs214Project {

    private static final Path TEST_OUTPUT_DIRECTORY = Path.of("build", "test-output");

    private final PrintStream originalErr = System.err;
    private ByteArrayOutputStream errContent;

    @BeforeEach
    public void setUp() throws Exception {
        Files.createDirectories(TEST_OUTPUT_DIRECTORY);
        errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));
    }

    @AfterEach
    public void tearDown() {
        System.setErr(originalErr);
    }

    @Test
    public void testPA1_DefaultModeRuns() {

        Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("cs214-pa1.csv");

        Cs214Project.main(new String[] {
                "database/files/file1.csv",
                outputPath.toString()
        });

        assertTrue(Files.exists(outputPath));
    }

    @Test
    public void testPA2_ModeRuns() {

        Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("cs214-pa2.csv");

        Cs214Project.main(new String[] {
                "database/files/file2.csv",
                outputPath.toString(),
                "-a"
        });

        assertTrue(Files.exists(outputPath));
    }

    @Test
    public void testPA3_ModeRuns() {

        Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("cs214-pa3.csv");

        Cs214Project.main(new String[] {
                "database/files/file2.csv",
                outputPath.toString(),
                "-u"
        });

        assertTrue(Files.exists(outputPath));
    }

    @Test
    public void testPA4_ModeRuns() {

        Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("cs214-pa4.csv");

        Cs214Project.main(new String[] {
                "database/files/file4.csv",
                outputPath.toString(),
                "-p"
        });

        assertTrue(Files.exists(outputPath));
    }

    @Test
    public void testPA5_ModeRuns() {

        Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("cs214-pa5.csv");

        Cs214Project.main(new String[] {
                "database/files/file3.csv",
                outputPath.toString(),
                "-r",
                "song3",
                "song5",
                "song6"
        });

        assertTrue(Files.exists(outputPath));
    }

    @Test
    public void testPA6_ModeRuns() {

        Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("cs214-pa6.csv");

        Cs214Project.main(new String[] {
                "database/files/rock.csv",
                outputPath.toString(),
                "-s",
                "1",
                "Bohemian Rhapsody"
        });

        assertTrue(Files.exists(outputPath));
    }

    @Test
    public void testUnsupportedArgumentPrintsError() {

        Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("unsupported.csv");

        Cs214Project.main(new String[] {
                "database/files/file1.csv",
                outputPath.toString(),
                "-x"
        });

        assertTrue(errContent.toString().contains("unsupported argument"));
    }

    @Test
    public void testInvalidFileTypePrintsError() {

        Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("invalid-file.csv");

        Cs214Project.main(new String[] {
                "database/files/file1.txt",
                outputPath.toString()
        });

        assertTrue(errContent.toString().contains("input file must be CSV"));
    }

    @Test
    public void testTooFewArgumentsPrintsError() {

        Cs214Project.main(new String[] {});

        assertTrue(errContent.toString().contains("invalid arguments"));
    }

    @Test
    public void testMainDoesNotThrowOnValidRun() {

        Path outputPath = TEST_OUTPUT_DIRECTORY.resolve("valid-main.csv");

        assertDoesNotThrow(() -> Cs214Project.main(new String[] {
                "database/files/file1.csv",
                outputPath.toString()
        }));
    }
}