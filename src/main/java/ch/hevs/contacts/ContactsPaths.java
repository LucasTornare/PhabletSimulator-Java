package ch.hevs.contacts;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import ch.hevs.phablet.util.PhabletPaths;

/**
 * Centralized utility class for managing file paths in the Contacts
 * application.
 * All paths related to contacts, images, and cache should be retrieved from
 * this class.
 */
public class ContactsPaths {

    private static final String CONTACTS_DIR_NAME = "contacts";
    private static final String CONTACTS_FILE_NAME = "contacts.json";
    private static final String CACHE_DIR_NAME = "cache";

    /**
     * Gets the main directory for contact data storage.
     *
     * @return The path to the contacts directory.
     */
    public static Path getContactsDir() {
        return PhabletPaths.getHevsDataDir().resolve(CONTACTS_DIR_NAME);
    }

    /**
     * Gets the file where contacts are stored as JSON.
     *
     * @return The contacts file path.
     */
    public static File getContactsFile() {
        return getContactsDir().resolve(CONTACTS_FILE_NAME).toFile();
    }

    /**
     * Gets the map cache directory.
     *
     * @return The path to the map cache directory.
     */
    public static Path getMapCacheDir() {
        return getContactsDir().resolve(CACHE_DIR_NAME);
    }

    /**
     * Ensures all necessary directories exist.
     * Creates them if they do not exist.
     *
     * @throws UncheckedIOException If directories cannot be created.
     */
    public static void ensureDirectories() {
        try {
            Files.createDirectories(getContactsDir());
            Files.createDirectories(getMapCacheDir());
        } catch (IOException e) {
            System.err.println("Failed to create contacts directories. Reason: " + e.getMessage());
            throw new UncheckedIOException("Cannot create contacts directories", e);
        }
    }
}
