package ch.hevs.tradingLens.models;

import java.time.Instant;
import java.util.List;



/**
 * Stock domain model for TradingLens app.
 * Holds real-time data, historical series, and last update timestamp.
 * AI has been used to code part of this code.
 */
public class Stock {
    private String symbol;
    private String companyName;
    private double currentPrice;
    private double open;
    private double high;
    private double low;
    private double previousClose;
    private double volume;
    private List<HistoricalPricePoint> history;
    private Instant lastUpdated;

    // Constructors, Getters, and Setters

    /**
     * Constructs a new Stock instance.
     *
     * @param symbol      The stock ticker symbol (e.g., "AAPL")
     * @param companyName The full company name
     */
    public Stock(String symbol, String companyName) {
        this.symbol = symbol;
        this.companyName = companyName;
        this.lastUpdated = Instant.now();
    }

    /**
     * Gets the stock symbol.
     * @return the stock symbol
     */
    public String getSymbol() { return symbol; }

    /**
     * Sets the stock symbol.
     * @param symbol the stock symbol to set
     */
    public void setSymbol(String symbol) { this.symbol = symbol; }

    /**
     * Gets the company name.
     * @return the company name
     */
    public String getCompanyName() { return companyName; }

    /**
     * Sets the company name.
     * @param companyName the company name to set
     */
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    /**
     * Gets the current price.
     * @return the current price
     */
    public double getCurrentPrice() { return currentPrice; }

    /**
     * Sets the current price.
     * @param currentPrice the current price to set
     */
    public void setCurrentPrice(double currentPrice) { this.currentPrice = currentPrice; }

    /**
     * Gets the opening price.
     * @return the opening price
     */
    public double getOpen() { return open; }

    /**
     * Sets the opening price.
     * @param open the opening price to set
     */
    public void setOpen(double open) { this.open = open; }

    /**
     * Gets the high price of the day.
     * @return the high price
     */
    public double getHigh() { return high; }

    /**
     * Sets the high price of the day.
     * @param high the high price to set
     */
    public void setHigh(double high) { this.high = high; }

    /**
     * Gets the low price of the day.
     * @return the low price
     */
    public double getLow() { return low; }

    /**
     * Sets the low price of the day.
     * @param low the low price to set
     */
    public void setLow(double low) { this.low = low; }

    /**
     * Gets the previous close price.
     * @return the previous close price
     */
    public double getPreviousClose() { return previousClose; }

    /**
     * Sets the previous close price.
     * @param previousClose the previous close price to set
     */
    public void setPreviousClose(double previousClose) { this.previousClose = previousClose; }

    /**
     * Gets the trading volume.
     * @return the volume
     */
    public double getVolume() { return volume; }

    /**
     * Sets the trading volume.
     * @param volume the volume to set
     */
    public void setVolume(double volume) { this.volume = volume; }

    /**
     * Gets the list of historical price points.
     * @return the history list
     */
    public List<HistoricalPricePoint> getHistory() { return history; }

    /**
     * Sets the list of historical price points.
     * @param history the history list to set
     */
    public void setHistory(List<HistoricalPricePoint> history) { this.history = history; }

    /**
     * Gets the last update timestamp.
     * @return the last update timestamp
     */
    public Instant getLastUpdated() { return lastUpdated; }

    /**
     * Sets the last update timestamp.
     * @param lastUpdated the timestamp to set
     */
    public void setLastUpdated(Instant lastUpdated) { this.lastUpdated = lastUpdated; }
}