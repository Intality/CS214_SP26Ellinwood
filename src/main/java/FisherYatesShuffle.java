import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Shuffles song lists using the Fisher-Yates shuffle algorithm.
 *
 * <p>
 * The shuffle returns a new list, so the original song list is not
 * modified. This is used by the final project next-song feature.
 * </p>
 *
 * @author Shawn Ellinwood
 */

public class FisherYatesShuffle {

    /**
     * Shuffles a list of songs using a new random number generator.
     *
     * @param originalSongs the original list of songs to shuffle
     * @return a shuffled copy of the original song list
     * @throws IllegalArgumentException if the original song list is null
     */

    public static List<String> shuffle(List<String> originalSongs) {
        return shuffle(originalSongs, new Random());
    }

    /**
     * Shuffles a list of songs using the provided random number generator.
     *
     * @param originalSongs the original list of songs to shuffle
     * @param random        the random number generator used for shuffling
     * @return a shuffled copy of the original song list
     * @throws IllegalArgumentException if the original song list is null
     */

    public static List<String> shuffle(
            List<String> originalSongs,
            Random random) {

        if (originalSongs == null) {
            throw new IllegalArgumentException("playlist cannot be null");
        }

        List<String> shuffledSongs = new ArrayList<>(originalSongs);

        int currentIndex = shuffledSongs.size() - 1;

        while (currentIndex > 0) {
            int randomIndex = random.nextInt(currentIndex + 1);

            swap(shuffledSongs, currentIndex, randomIndex);

            currentIndex--;
        }

        return shuffledSongs;
    }

    private static void swap(
            List<String> songs,
            int firstIndex,
            int secondIndex) {

        String temporarySong = songs.get(firstIndex);
        songs.set(firstIndex, songs.get(secondIndex));
        songs.set(secondIndex, temporarySong);
    }
}