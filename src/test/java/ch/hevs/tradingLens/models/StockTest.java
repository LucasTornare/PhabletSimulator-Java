package ch.hevs.tradingLens.models;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link Stock} domain model.
 *
 * <p>
 * Verifies that the Stock object correctly handles its state,
 * particularly initialization and timestamp updates.
 * </p>
 */
public class StockTest {

    @Test
    public void testStockInitializationAndUpdate() {
        // Arrange
        String symbol = "GOOGL";
        String name = "Alphabet Inc.";
        Stock stock = new Stock(symbol, name);

        // Assert Initial State
        assertEquals(symbol, stock.getSymbol());
        assertEquals(name, stock.getCompanyName());
        assertNotNull(stock.getLastUpdated(), "Last updated should be set on creation");

        // Act: Update prices
        stock.setCurrentPrice(2000.0);
        stock.setHigh(2010.0);
        stock.setLow(1990.0);

        // Simulate a time update
        Instant newTime = Instant.now().plusSeconds(60);
        stock.setLastUpdated(newTime);

        // Assert Updated State
        assertEquals(2000.0, stock.getCurrentPrice());
        assertEquals(2010.0, stock.getHigh());
        assertEquals(1990.0, stock.getLow());
        assertEquals(newTime, stock.getLastUpdated(), "Last updated timestamp should be updated");
    }
}