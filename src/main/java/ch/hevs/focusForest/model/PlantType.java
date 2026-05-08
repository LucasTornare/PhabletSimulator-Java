package ch.hevs.focusForest.model;

import ch.hevs.focusForest.util.FFIcons;

import javax.swing.*;

/**
 * Represents the type of plant used in FocusForest.
 *
 * <p>
 * Each {@code PlantType} is associated with a specific icon file.
 * The enum centralizes this mapping to avoid hardcoding image names
 * throughout the UI code.
 * </p>
 *
 * <p>
 * Icon loading and scaling are delegated to {@link FFIcons},
 * ensuring consistent image handling across the application
 * and compatibility with executable JAR files.
 * </p>
 */
public enum PlantType {

    /** Tree plant type (used for focus sessions displayed as trees). */
    TREE("treeFocusPage.png"),

    /** Flower plant type (alternative visual representation). */
    FLOWER("flower.png");

    /** Icon file name associated with the plant type. */
    private final String fileName;

    /**
     * Creates a plant type with its associated icon file.
     *
     * @param fileName the icon file name stored in resources
     */
    PlantType(String fileName) {
        this.fileName = fileName;
    }

    /**
     * Creates a scaled icon representing this plant type.
     *
     * <p>
     * The icon is loaded and scaled using {@link FFIcons} to ensure
     * consistent sizing and correct resource loading when running
     * from a JAR file.
     * </p>
     *
     * @param size the desired width and height in pixels
     * @return a scaled {@link ImageIcon} for this plant type
     */
    public ImageIcon createIcon(int size) {
        return FFIcons.loadScaled(fileName, size, size);
    }
}
