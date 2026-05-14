/**
 * Tracks rating statistics for a song or user.
 *
 * This class stores the rating count, running mean, and population standard
 * deviation data used throughout the statistics, prediction, and recommendation
 * pipeline.
 *
 * @author Shawn Ellinwood
 */

public class SongStatistics {

    private int count;

    private double mean;

    private double sumSquared;

    /**
     * Adds a rating and updates the running statistics.
     *
     * @param rating the rating value to add
     */

    public void addRating(int rating) {

        count++;

        // Welford's online algorithm.
        double delta = rating - mean;

        mean += delta / count;

        sumSquared += delta * (rating - mean);
    }

    /**
     * Gets the number of ratings added.
     *
     * @return the rating count
     */

    public int getRatingCount() {

        return count;
    }

    /**
     * Gets the current mean rating.
     *
     * @return the mean rating
     */

    public double getMean() {

        return mean;
    }

    /**
     * Gets the population standard deviation of the ratings.
     *
     * @return the population standard deviation
     */

    public double getPopulationStandardDeviation() {

        if (count == 0) {
            return 0;
        }

        return Math.sqrt(sumSquared / count);
    }
}