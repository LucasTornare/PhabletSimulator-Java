package ch.hevs.tradingLens.models;

/**
 * Represents a single historical price/time point for a stock.
 * AI has been used to code part of this code.
 */
public class HistoricalPricePoint {
    private long timestamp; // epoch seconds
    private double close;

    public HistoricalPricePoint(long timestamp, double close) {
        this.timestamp = timestamp;
        this.close = close;
    }

    /**
     * Gets the timestamp of this price point.
     *
     * @return the epoch timestamp in seconds
     */
    public long getTimestamp() { return timestamp; }

    /**
     * Gets the closing price.
     *
     * @return the closing price value
     */
    public double getClose() { return close; }
}