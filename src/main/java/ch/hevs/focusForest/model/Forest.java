package ch.hevs.focusForest.model;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a forest in the FocusForest application.
 *
 * <p>
 * A forest groups multiple focus sessions (plants) and stores
 * aggregated statistics such as total focus time and number of sessions.
 * </p>
 *
 * <p>
 * The forest color is stored as a hexadecimal string to make
 * JSON persistence simple and robust.
 * </p>
 */
public class Forest {

    private String name;
    private int treesPlanted;
    private int focusMinutes;
    private List<Plant> plants;
    private String colorHex;

    /**
     * Creates a new forest with initial values.
     *
     * <p>
     * Defensive checks ensure that invalid values (null or negative)
     * do not break the application.
     * </p>
     */
    public Forest(String name, int treesPlanted, int focusMinutes, String colorHex) {

        if (name == null) {
            this.name = "";
        } else {
            this.name = name.trim();
        }

        if (treesPlanted < 0) {
            this.treesPlanted = 0;
        } else {
            this.treesPlanted = treesPlanted;
        }

        if (focusMinutes < 0) {
            this.focusMinutes = 0;
        } else {
            this.focusMinutes = focusMinutes;
        }

        // Assign default color to avoid issues with missing or older data
        if (colorHex == null || colorHex.trim().isEmpty()) {
            this.colorHex = "#78C878";
        } else {
            this.colorHex = colorHex.trim();
        }

        this.plants = new ArrayList<>();
    }

    /**
     * Removes a plant from the forest and updates aggregated values.
     *
     * <p>
     * Statistics are updated only if the plant was effectively removed
     * from the internal list.
     * </p>
     */
    public void removePlant(Plant plant) {
        if (plant == null) {
            return;
        }

        if (plants.remove(plant)) {
            if (treesPlanted > 0) {
                treesPlanted = treesPlanted - 1;
            }

            int duration = plant.getDuration();
            if (duration < 0) {
                duration = 0;
            }

            focusMinutes = focusMinutes - duration;
            if (focusMinutes < 0) {
                focusMinutes = 0;
            }
        }
    }

    /**
     * Adds a plant to the forest.
     *
     * <p>
     * Aggregated statistics are updated in class "FocusStats" when a focus session
     * is validated, not at this stage.
     * </p>
     */
    public void addPlant(Plant plant) {
        plants.add(plant);
    }

    public List<Plant> getPlants() {
        return plants;
    }

    public String getName() {
        return name;
    }

    public int getTreesPlanted() {
        return treesPlanted;
    }

    public int getFocusMinutes() {
        return focusMinutes;
    }

    public void setFocusMinutes(int focusMinutes) {
        this.focusMinutes = focusMinutes;
    }

    public void setTreesPlanted(int treesPlanted) {
        this.treesPlanted = treesPlanted;
    }

    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the forest color as a hexadecimal string.
     *
     * <p>
     * A default value is returned if the stored color is null or empty,
     * ensuring UI stability.
     * </p>
     */
    public String getColorHex() {
        if (colorHex == null || colorHex.trim().isEmpty()) {
            return "#78C878";
        }
        return colorHex;
    }

    /**
     * Sets the forest color using a hexadecimal string.
     *
     * <p>
     * If the provided value is null or empty, a default color is applied.
     * </p>
     */
    public void setColorHex(String colorHex) {
        if (colorHex == null || colorHex.trim().isEmpty()) {
            this.colorHex = "#78C878";
        } else {
            this.colorHex = colorHex.trim();
        }
    }

    /**
     * Converts the stored hexadecimal color into a {@link Color}
     * for use in the Swing UI.
     */
    public Color getColor() {
        return Color.decode(getColorHex());
    }
}
