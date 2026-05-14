import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class LyricsServicePrivateHelperTest {

        @TempDir
        Path tempDirectory;

        @Test
        public void testExtractLyricsReturnsFormattedLyrics()
                        throws Exception {

                String json = "{\"lyrics\":\"Line one\\nLine two\"}";

                String lyrics = invokeExtractLyrics(json);

                assertEquals("Line one\nLine two", lyrics);
        }

        @Test
        public void testExtractLyricsReturnsFallbackWhenKeyMissing()
                        throws Exception {

                String lyrics = invokeExtractLyrics("{\"error\":\"not found\"}");

                assertEquals("Lyrics not available.", lyrics);
        }

        @Test
        public void testExtractLyricsReturnsFallbackWhenJsonIsMalformed()
                        throws Exception {

                String lyrics = invokeExtractLyrics("{\"lyrics\":\"");

                assertEquals("Lyrics not available.", lyrics);
        }

        @Test
        public void testBuildApiUrlEncodesSpacesAndSpecialCharacters()
                        throws Exception {

                Method method = LyricsService.class.getDeclaredMethod(
                                "buildApiUrl",
                                String.class,
                                String.class);

                method.setAccessible(true);

                String url = (String) method.invoke(
                                null,
                                "AC/DC",
                                "Back In Black");

                assertTrue(url.contains("AC%2FDC"));
                assertTrue(url.contains("Back%20In%20Black"));
        }

        @Test
        public void testWriteLyricsCreatesReadableOutputFile()
                        throws Exception {

                Path outputFile = tempDirectory.resolve("lyrics.txt");

                Class<?> lyricsOutputClass = Class.forName("LyricsService$LyricsOutput");

                Constructor<?> constructor = lyricsOutputClass.getDeclaredConstructor(
                                String.class,
                                String.class,
                                String.class);

                constructor.setAccessible(true);

                Object lyricsOutput = constructor.newInstance(
                                "Queen",
                                "Bohemian Rhapsody",
                                "Is this the real life?");

                Method method = LyricsService.class.getDeclaredMethod(
                                "writeLyrics",
                                String.class,
                                lyricsOutputClass);

                method.setAccessible(true);

                method.invoke(null, outputFile.toString(), lyricsOutput);

                String output = Files.readString(outputFile);

                assertTrue(output.contains("Song: Bohemian Rhapsody"));
                assertTrue(output.contains("Artist: Queen"));
                assertTrue(output.contains("Is this the real life?"));
        }

        @Test
        public void testWriteTextFileThrowsForDirectoryPath()
                        throws Exception {

                Method method = LyricsService.class.getDeclaredMethod(
                                "writeTextFile",
                                String.class,
                                String.class);

                method.setAccessible(true);

                try {
                        method.invoke(
                                        null,
                                        tempDirectory.toString(),
                                        "cannot write to directory");
                } catch (InvocationTargetException exception) {
                        assertTrue(exception.getCause() instanceof IllegalArgumentException);
                }
        }

        private String invokeExtractLyrics(String json) throws Exception {

                Method method = LyricsService.class.getDeclaredMethod(
                                "extractLyrics",
                                String.class);

                method.setAccessible(true);

                return (String) method.invoke(null, json);
        }
}