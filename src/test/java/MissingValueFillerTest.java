import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

public class MissingValueFillerTest {

    @Test
    public void testMatrixHasNoMissingAfterFill() {

        List<String> lines = List.of(
                "song1,user1,5",
                "song2,user2,3"
        );

        Map<String, Map<String, Integer>> matrix =
                RatingMatrixBuilder.build(lines);

        MissingValueFiller.fill(matrix, lines);

        Set<String> expectedUsers = Set.of("user1", "user2");

        for (Map<String, Integer> row : matrix.values()) {
            assertEquals(expectedUsers.size(), row.size());
            assertEquals(expectedUsers, row.keySet());
            assertFalse(row.containsValue(null));
        }
    }
}