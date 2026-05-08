package ch.hevs.tradingLens.models;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link Quote} model.
 *
 * <p>
 * This class verifies the mathematical logic used to calculate
 * price variations (absolute and percentage).
 * </p>
 */
public class QuoteTest {

    @Test
    public void testPriceChangeCalculations() {
        // Arrange: Create a Quote (Current, Open, High, Low, PreviousClose)
        // Current: 150.0, Previous: 100.0
        Quote quote = new Quote(150.0, 100.0, 155.0, 95.0, 100.0);

        // Act & Assert:
        // Absolute change should be 150 - 100 = 50
        assertEquals(50.0, quote.changeAbs(), 0.001, "Absolute change should be 50.0");

        // Percentage change should be (50 / 100) * 100 = 50%
        assertEquals(50.0, quote.changePct(), 0.001, "Percentage change should be 50.0%");
    }

    @Test
    public void testPriceChangeWithZeroPreviousClose() {
        // Edge case: Previous close is 0 (avoid division by zero)
        Quote quote = new Quote(150.0, 150.0, 150.0, 150.0, 0.0);

        // Assert
        assertEquals(0.0, quote.changePct(), "Percentage change should be 0 if previous close is 0 to avoid Infinity/NaN");
    }
}