import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class RatingMatrixBuilderTest {

        @Test
        public void testBuildMatrixBasic() {

                List<String> lines = List.of(
                                "song1,user1,5",
                                "song1,user2,3",
                                "song2,user1,4");

                Map<String, Map<String, Integer>> matrix = RatingMatrixBuilder.build(lines);

                assertEquals(2, matrix.size());
                assertTrue(matrix.containsKey("song1"));
                assertEquals(2, matrix.get("song1").size());
        }

        @Test
        public void testMatrixMissingUser() {

                List<String> lines = List.of(
                                "song1,user1,5");

                Map<String, Map<String, Integer>> matrix = RatingMatrixBuilder.build(lines);

                assertFalse(matrix.get("song1").containsKey("user2"));
        }
}