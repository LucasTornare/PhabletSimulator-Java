package ch.hevs.tradingLens.models;

/**
 * Small model for a real-time quote.
 * AI has been used to code part of this code.
 */
public class Quote {
    public final double current;
    public final double open;
    public final double high;
    public final double low;
    public final double previousClose;

    /**
     * Constructs a new Quote with the specified market data.
     *
     * @param current       The current trading price
     * @param open          The opening price for the day
     * @param high          The highest price of the day
     * @param low           The lowest price of the day
     * @param previousClose The closing price of the previous trading day
     */
    public Quote(double current, double open, double high, double low, double previousClose) {
        this.current = current;
        this.open = open;
        this.high = high;
        this.low = low;
        this.previousClose = previousClose;
    }

    /**
     * Calculates the absolute price change since the previous close.
     *
     * @return the absolute change value
     */
    public double changeAbs() { return current - previousClose; }

    /**
     * Calculates the percentage price change since the previous close.
     *
     * @return the percentage change value
     */
    public double changePct() { return previousClose == 0 ? 0 : (changeAbs() / previousClose) * 100.0; }
}
