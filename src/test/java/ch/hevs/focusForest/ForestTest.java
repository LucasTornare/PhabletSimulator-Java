package ch.hevs.focusForest;

import ch.hevs.focusForest.model.Forest;
import ch.hevs.focusForest.model.Plant;
import ch.hevs.focusForest.model.PlantType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link Forest} model.
 *
 * <p>
 * This test class verifies the core behavior of a Forest:
 * </p>
 * <ul>
 *   <li>Correct initialization through the constructor</li>
 *   <li>Basic getters and setters</li>
 *   <li>Adding and removing plants</li>
 *   <li>Consistency of derived values (trees planted and focus minutes)</li>
 *   <li>Protection against invalid or negative values</li>
 * </ul>
 *
 * <p>
 * These tests focus on business logic only and do not involve any UI
 * or persistence layer.
 * </p>
 */
public class ForestTest {

    /**
     * Tests the Forest constructor and basic getters/setters.
     *
     * <p>
     * Verifies that:
     * </p>
     * <ul>
     *   <li>Constructor correctly initializes fields</li>
     *   <li>Setters correctly update the state</li>
     * </ul>
     */
    @Test
    public void testConstructorAndBasicGettersSetters() {
        Forest f = new Forest("Test1", 2, 45, "#78C878");

        assertEquals("Test1", f.getName());
        assertEquals(2, f.getTreesPlanted());
        assertEquals(45, f.getFocusMinutes());

        f.setName("Test2");
        f.setTreesPlanted(2);
        f.setFocusMinutes(30);

        assertEquals("Test2", f.getName());
        assertEquals(2, f.getTreesPlanted());
        assertEquals(30, f.getFocusMinutes());
    }

    /**
     * Tests adding a {@link Plant} to a Forest.
     *
     * <p>
     * Verifies that the plant is correctly stored in the internal list.
     * </p>
     */
    @Test
    public void testPlantAddToForest() {
        Forest f = new Forest("Test", 0, 0, "#78C878");
        LocalDate today = LocalDate.now();
        Plant plant = new Plant(15, PlantType.TREE, today);

        f.addPlant(plant);

        assertEquals(1, f.getPlants().size());
        assertEquals(plant, f.getPlants().get(0));
    }

    /**
     * Tests removing a {@link Plant} from a Forest.
     *
     * <p>
     * Verifies that:
     * </p>
     * <ul>
     *   <li>The plant is removed from the list</li>
     *   <li>The tree counter is decremented</li>
     *   <li>The focus time is reduced accordingly</li>
     * </ul>
     */
    @Test
    public void testPlantRemoveFromForest() {
        Forest f = new Forest("Test", 2, 50, "#78C878");
        LocalDate today = LocalDate.now();
        Plant plant = new Plant(15, PlantType.TREE, today);
        f.addPlant(plant);

        f.removePlant(plant);

        assertEquals(0, f.getPlants().size());
        assertEquals(1, f.getTreesPlanted());
        assertEquals(35, f.getFocusMinutes());
    }

    /**
     * Tests that removing a plant never results in negative values.
     *
     * <p>
     * Even if the plant duration is greater than the stored focus time,
     * the Forest state must remain valid.
     * </p>
     */
    @Test
    public void testRemoveStay0() {
        Forest forest = new Forest("Test", 0, 10, "#78C878");

        LocalDate today = LocalDate.now();
        Plant plant = new Plant(20, PlantType.TREE, today);

        forest.addPlant(plant);
        forest.removePlant(plant);

        assertEquals(0, forest.getTreesPlanted());
        assertEquals(0, forest.getFocusMinutes());
    }

    /**
     * Tests removing a plant that is not part of the Forest.
     *
     * <p>
     * The Forest state must remain unchanged if the plant does not exist
     * in the internal list.
     * </p>
     */
    @Test
    public void testRemovePlantDoesNothingIfNotPresent() {
        Forest forest = new Forest("Test", 3, 40, "#78C878");

        LocalDate today = LocalDate.now();
        Plant plant = new Plant(10, PlantType.TREE, today);

        forest.removePlant(plant);

        assertEquals(3, forest.getTreesPlanted());
        assertEquals(40, forest.getFocusMinutes());
        assertEquals(0, forest.getPlants().size());
    }
}
