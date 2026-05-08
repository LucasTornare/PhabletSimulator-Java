package ch.hevs.focusForest.service;

import ch.hevs.focusForest.model.Forest;

import java.util.List;

/**
 * Aggregates global focus statistics across all forests.
 *
 * <p>
 * This class is an immutable data holder that represents
 * overall focus statistics computed from multiple forests.
 * </p>
 *
 * <p>
 * It is mainly used to decouple statistic computation from
 * UI and service layers.
 * </p>
 */
public final class FocusStats {

    private final int totalTrees;
    private final int totalFocusMinutes;

    /**
     * Creates a new immutable statistics object.
     *
     * @param totalTrees total number of planted trees
     * @param totalFocusMinutes total focus time in minutes
     */
    public FocusStats(int totalTrees, int totalFocusMinutes) {
        this.totalTrees = totalTrees;
        this.totalFocusMinutes = totalFocusMinutes;
    }

    public int getTotalTrees() {
        return totalTrees;
    }

    public int getTotalFocusMinutes() {
        return totalFocusMinutes;
    }

    /**
     * Computes aggregated statistics from a list of forests.
     *
     * <p>
     * This method iterates over all forests and sums their
     * stored aggregated values.
     * </p>
     *
     * @param forests list of forests
     * @return aggregated focus statistics
     */
    public static FocusStats compute(List<Forest> forests) {
        int totalTrees = 0;
        int totalFocus = 0;

        for (Forest f : forests) {
            totalTrees += f.getTreesPlanted();
            totalFocus += f.getFocusMinutes();
        }

        return new FocusStats(totalTrees, totalFocus);
    }
}
