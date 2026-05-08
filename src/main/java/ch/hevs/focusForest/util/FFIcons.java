package ch.hevs.focusForest.util;

import javax.swing.*;
import java.awt.*;

/**
 * Utility class responsible for loading application icons from the classpath.
 *
 * <p>
 * This class ensures that icons are loaded correctly both in the IDE
 * and when the application is packaged as a JAR.
 * </p>
 *
 * <p>
 * All icon loading and scaling logic is centralized here to avoid
 * duplicated code and resource path issues.
 * </p>
 */
public final class FFIcons {

    /**
     * Base classpath directory where FocusForest icons are stored.
     * In a JAR, resources are accessed via the classpath, not the file system.
     */
    private static final String BASE_PATH = "/FocusForest/";

    private FFIcons() {
        // Utility class: no instances allowed
    }

    /**
     * Loads an icon from the classpath without resizing it.
     *
     * <p>
     * If the icon cannot be found, the method logs an error and returns null
     * instead of crashing the application.
     * </p>
     *
     * @param fileName the icon file name (e.g. "tree.png")
     * @return the loaded ImageIcon, or null if not found
     */
    public static ImageIcon load(String fileName) {
        java.net.URL url = FFIcons.class.getResource(BASE_PATH + fileName);
        if (url == null) {
            System.err.println("Icon not found: " + fileName);
            return null;
        }
        return new ImageIcon(url);
    }

    /**
     * Loads an icon from the classpath and scales it to the given size.
     *
     * <p>
     * Scaling is done using {@link Image#SCALE_SMOOTH} to preserve visual quality.
     * </p>
     *
     * @param fileName the icon file name
     * @param width desired width in pixels
     * @param height desired height in pixels
     * @return a scaled ImageIcon, or null if the base icon cannot be loaded
     */
    public static ImageIcon loadScaled(String fileName, int width, int height) {
        ImageIcon base = load(fileName);
        if (base == null) {
            return null;
        }

        Image scaled = base.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);

        return new ImageIcon(scaled);
    }
}
