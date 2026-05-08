package ch.hevs.tradingLens.models;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link CandleSeries}.
 *
 * <p>
 * Verifies that the series correctly identifies min/max prices
 * and sums up volumes from a list of data.
 * </p>
 */
public class CandleSeriesTest {

    @Test
    public void testSeriesAggregation() {
        // Arrange: Mock data
        List<Long> timestamps = Arrays.asList(1000L, 2000L, 3000L);
        List<Double> prices = Arrays.asList(10.0, 50.0, 5.0); // Min is 5.0, Max is 50.0
        List<Double> volumes = Arrays.asList(100.0, 200.0, 300.0); // Sum is 600.0

        CandleSeries series = new CandleSeries(timestamps, prices, volumes);

        // Act & Assert
        assertFalse(series.isEmpty(), "Series should not be empty");
        assertEquals(5.0, series.getMinPrice(), 0.001, "Min price should be 5.0");
        assertEquals(50.0, series.getMaxPrice(), 0.001, "Max price should be 50.0");
        assertEquals(600.0, series.getTotalVolume(), 0.001, "Total volume should be 600.0");
        assertEquals(1000L, series.getEarliestTimestamp());
        assertEquals(3000L, series.getLatestTimestamp());
    }

    @Test
    public void testEmptySeries() {
        // Arrange: Empty lists
        CandleSeries series = new CandleSeries(Collections.emptyList(), Collections.emptyList(), Collections.emptyList());

        // Act & Assert
        assertTrue(series.isEmpty(), "Series should be identified as empty");
        assertEquals(0.0, series.getMinPrice(), "Min price of empty series should be 0");
        assertEquals(0.0, series.getTotalVolume(), "Total volume of empty series should be 0");
    }
}