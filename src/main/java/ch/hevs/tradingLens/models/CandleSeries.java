package ch.hevs.tradingLens.models;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Simple container for candle series (daily close values).
 * AI has been used to code part of this code.
 */
public class CandleSeries {
    public final List<Long> timestamps; // unix days or indices
    public final List<Double> closes;
    public final List<Double> volumes; // List to store volume data

    // Constructor
    public CandleSeries(List<Long> timestamps, List<Double> closes, List<Double> volumes) {
        this.timestamps = timestamps;
        this.closes = closes;
        this.volumes = volumes;
    }

    /**
     * Checks if the data series is empty
     * @return true if empty
     */
    public boolean isEmpty() {
        return timestamps == null || closes == null || timestamps.isEmpty() || closes.isEmpty();
    }

    /**
     * Gets the earliest timestamp in the series
     * @return earliest timestamp or 0 if empty
     */
    public long getEarliestTimestamp() {
        if (isEmpty()) return 0;
        return Collections.min(timestamps);
    }

    /**
     * Gets the latest timestamp in the series
     * @return latest timestamp or 0 if empty
     */
    public long getLatestTimestamp() {
        if (isEmpty()) return 0;
        return Collections.max(timestamps);
    }

    /**
     * Gets the minimum price in the series
     * @return minimum price or 0 if empty
     */
    public double getMinPrice() {
        if (isEmpty()) return 0;
        return Collections.min(closes);
    }

    /**
     * Gets the maximum price in the series
     * @return maximum price or 0 if empty
     */
    public double getMaxPrice() {
        if (isEmpty()) return 0;
        return Collections.max(closes);
    }

    /**
     * Calculates the total volume for this series
     * @return sum of all volumes
     */
    public double getTotalVolume() {
        if (volumes == null || volumes.isEmpty()) return 0;
        double sum = 0;
        for (Double v : volumes) {
            sum += v;
        }
        return sum;
    }

    /**
     * Gets the timestamps list
     * @return timestamps list
     */
    public List<Long> getTimestamps() {
        return timestamps;
    }

    /**
     * Gets the prices list
     * @return prices list
     */
    public List<Double> getPrices() {
        return closes;
    }
}