import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class SongFilterTest {

    @Test
    public void testRemovesConstantSongs() {

        Map<String, Map<String, Integer>> matrix = new HashMap<>();

        matrix.put("song1", Map.of("u1", 3, "u2", 3));
        matrix.put("song2", Map.of("u1", 2, "u2", 5));

        SongFilter.removeLowVarianceSongs(matrix);

        assertFalse(matrix.containsKey("song1"));
        assertTrue(matrix.containsKey("song2"));
    }

    @Test
    public void testKeepsNonConstantSongs() {

        Map<String, Map<String, Integer>> matrix = new HashMap<>();

        matrix.put("song1", Map.of("u1", 1, "u2", 5));
        matrix.put("song2", Map.of("u1", 2, "u2", 3));

        SongFilter.removeLowVarianceSongs(matrix);

        assertTrue(matrix.containsKey("song1"));
        assertTrue(matrix.containsKey("song2"));
    }

    @Test
    public void testAllSongsRemoved() {

        Map<String, Map<String, Integer>> matrix = new HashMap<>();

        matrix.put("song1", Map.of("u1", 4, "u2", 4));
        matrix.put("song2", Map.of("u1", 2, "u2", 2));

        SongFilter.removeLowVarianceSongs(matrix);

        assertTrue(matrix.isEmpty());
    }

    @Test
    public void testSingleUserSongRemoved() {

        Map<String, Map<String, Integer>> matrix = new HashMap<>();

        matrix.put("song1", Map.of("u1", 5));

        SongFilter.removeLowVarianceSongs(matrix);

        assertFalse(matrix.containsKey("song1"));
    }

    @Test
    public void testEmptyMatrixDoesNothing() {

        Map<String, Map<String, Integer>> matrix = new HashMap<>();

        SongFilter.removeLowVarianceSongs(matrix);

        assertTrue(matrix.isEmpty());
    }

    @Test
    public void testRemoveLowVarianceSongsWithOriginalLinesVersion() {

        Map<String, Map<String, Integer>> matrix = new HashMap<>();

        matrix.put("song1", Map.of("u1", 3, "u2", 3));
        matrix.put("song2", Map.of("u1", 2, "u2", 5));

        List<String> originalLines = List.of(
                "song1,u1,3",
                "song1,u2,3",
                "song2,u1,2",
                "song2,u2,5");

        SongFilter.removeLowVarianceSongs(matrix, originalLines);

        assertFalse(matrix.containsKey("song1"));
        assertTrue(matrix.containsKey("song2"));
    }

    @Test
    public void testRemoveLowVarianceSongsIgnoresMalformedOriginalLine() {

        Map<String, Map<String, Integer>> matrix = new HashMap<>();

        matrix.put("song1", Map.of("u1", 3, "u2", 3));
        matrix.put("song2", Map.of("u1", 2, "u2", 5));

        List<String> originalLines = List.of(
                "song1,u1,3",
                "song1,u2,3",
                "song2,u1,2",
                "song2,u2,5",
                "bad,line");

        SongFilter.removeLowVarianceSongs(matrix, originalLines);

        assertFalse(matrix.containsKey("song1"));
        assertTrue(matrix.containsKey("song2"));
    }
}