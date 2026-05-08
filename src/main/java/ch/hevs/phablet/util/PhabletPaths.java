package ch.hevs.phablet.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Utility class providing access to the Phablet local data directory.
 *
 * <p>
 * All Phablet applications store their persistent data inside a shared
 * directory located in the user's home folder.
 * </p>
 *
 * <p>
 * Base directory structure:
 * </p>
 *
 * <pre>
 * {user.home}/phablet/data/ch/hevs
 * </pre>
 *
 * <p>
 * Each application is responsible for creating its own subdirectory
 * inside this base path (e.g. {@code focusForest}, {@code tradingLens}).
 * </p>
 *
 * <p>
 * The directory is automatically created if it does not exist.
 * </p>
 */
public class PhabletPaths {

    /**
     * Returns the base data directory for all Phablet applications.
     *
     * <p>
     * The directory is created automatically if it does not already exist.
     * If directory creation fails, the method still returns the intended path,
     * allowing the application to handle the error gracefully.
     * </p>
     *
     * @return the base Phablet data directory path
     */
    public static Path getHevsDataDir() {
        String userHome = System.getProperty("user.home");

        Path dir = Paths.get(userHome)
                .resolve("phablet")
                .resolve("data")
                .resolve("ch")
                .resolve("hevs");

        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            System.err.println("Failed to create data directory: " + dir);
        }

        return dir;
    }
}
