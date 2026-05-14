import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class UserPredictionCalculatorTest {

        @Test
        public void testPredictionGeneratesOutput() {

                List<String> input = List.of(
                                "song1,user1,5",
                                "song1,user2,3",
                                "song2,user2,4");

                List<String> result = UserPredictionCalculator.buildPredictions(input);

                assertTrue(result.size() > 1);
        }

        @Test
        public void testPredictionFile4Like() {

                List<String> input = List.of(
                                "Bohemian Rhapsody,charlie,4",
                                "All Star,alex,3",
                                "All Star,cameron,3",
                                "Sweet Home Alabama,charlie,3",
                                "We Will Rock You,alex,2",
                                "Sweet Home Alabama,cameron,3",
                                "Bohemian Rhapsody,cameron,1");

                List<String> result = UserPredictionCalculator.buildPredictions(input);

                assertTrue(result.contains("All Star,charlie,4"));
                assertTrue(result.contains("Bohemian Rhapsody,alex,2"));
        }

        @Test
        public void testPredictionProducesNaN() {

                List<String> input = List.of(
                                "song1,user1,1",
                                "song2,user2,5");

                List<String> result = UserPredictionCalculator.buildPredictions(input);

                boolean hasNaN = result.stream().anyMatch(line -> line.contains("NaN"));

                assertTrue(hasNaN);
        }

        @Test
        public void testPredictionClampBounds() {

                List<String> input = List.of(
                                "song1,user1,1",
                                "song2,user1,5",
                                "song1,user2,5",
                                "song2,user2,1",
                                "song3,user2,5");

                List<String> result = UserPredictionCalculator.buildPredictions(input);

                for (String line : result) {

                        if (line.equals("song,user,predicted rating")) {
                                continue;
                        }

                        String[] parts = line.split(",");
                        String value = parts[2];

                        if (!value.equals("NaN")) {
                                int rating = Integer.parseInt(value);
                                assertTrue(rating >= 1 && rating <= 5);
                        }
                }
        }

        @Test
        public void testHeaderIsCorrect() {

                List<String> input = List.of(
                                "song1,user1,5",
                                "song2,user2,3");

                List<String> result = UserPredictionCalculator.buildPredictions(input);

                assertEquals("song,user,predicted rating", result.get(0));
        }

        @Test
        public void testNoPredictionsThrows() {

                List<String> input = List.of(
                                "song1,user1,5",
                                "song1,user2,4");

                IllegalArgumentException exception = assertThrows(
                                IllegalArgumentException.class,
                                () -> UserPredictionCalculator.buildPredictions(input));

                assertEquals("no predictions to be made", exception.getMessage());
        }

        @Test
        public void testSingleUserThrows() {

                List<String> input = List.of(
                                "song1,user1,5",
                                "song2,user1,3");

                IllegalArgumentException exception = assertThrows(
                                IllegalArgumentException.class,
                                () -> UserPredictionCalculator.buildPredictions(input));

                assertEquals(
                                "at least two cooperative users are required for prediction",
                                exception.getMessage());
        }
}