package ch.hevs.focusForest;

import ch.hevs.focusForest.model.Plant;
import ch.hevs.focusForest.model.PlantType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for the {@link Plant} model.
 *
 * <p>
 * This test class verifies that a Plant is correctly initialized
 * and that its attributes can be accessed and modified using
 * getters and setters.
 * </p>
 *
 * <p>
 * The Plant model is a simple data object, so tests focus on
 * attribute consistency rather than complex business logic.
 * </p>
 */
public class PlantTest {

    /**
     * Tests the creation of a Plant and its attributes.
     *
     * <p>
     * Verifies that:
     * </p>
     * <ul>
     *   <li>The constructor correctly initializes duration, type and date</li>
     *   <li>Getters return the expected values</li>
     *   <li>Setters correctly update the Plant state</li>
     * </ul>
     */
    @Test
    public void testPlantAttributes() {
        LocalDate today = LocalDate.now();
        Plant plant = new Plant(15, PlantType.TREE, today);

        // Test attributes getters
        assertEquals(15, plant.getDuration());
        assertEquals(PlantType.TREE, plant.getType());
        assertEquals(today, plant.getLocalDate());

        // Test attributes setters
        LocalDate tomorrow = today.plusDays(1);
        plant.setDuration(30);
        plant.setType(PlantType.FLOWER);
        plant.setLocalDate(tomorrow);

        assertEquals(30, plant.getDuration());
        assertEquals(PlantType.FLOWER, plant.getType());
        assertEquals(tomorrow, plant.getLocalDate());
    }
}
