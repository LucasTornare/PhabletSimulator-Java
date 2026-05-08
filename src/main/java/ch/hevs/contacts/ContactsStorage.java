package ch.hevs.contacts;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.Objects;

/**
 * Handles the persistence of contacts and related assets (images, maps).
 * Stores contacts in a JSON file and manages directories for images and cache.
 */
public class ContactsStorage {
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /**
     * Saves a contact. If a contact with the same first and last name exists, it is
     * updated;
     * otherwise, a new contact is added.
     *
     * @param c The contact to save.
     * @throws IOException If there is an error writing to the file.
     */
    public static void save(Contact c) throws IOException {
        ContactsPaths.ensureDirectories();
        // Load all existing contacts
        List<Contact> contacts = loadAll();

        // Ensure the contact has an ID if it somehow doesn't
        if (c.getId() == null || c.getId().isEmpty()) {
            c.setId(UUID.randomUUID().toString());
        }

        // Check if contact already exists (by ID)
        boolean found = false;
        for (int i = 0; i < contacts.size(); i++) {
            Contact existing = contacts.get(i);

            // Migration support: if existing contact has no ID, we might need to match by
            // name
            // once, then it will get an ID when saved.
            boolean isMatch = false;
            if (existing.getId() != null && !existing.getId().isEmpty()) {
                isMatch = existing.getId().equals(c.getId());
            } else if (existing.getFirstName().equals(c.getFirstName()) &&
                    existing.getLastName().equals(c.getLastName())) {
                isMatch = true;
                // Update the existing contact's ID to match the one we are saving
                existing.setId(c.getId());
            }

            if (isMatch) {

                // Cache cleanup logic:
                // Check if the old contact had a map cache path that is different from the new
                // one
                String oldCachePath = existing.getMapCachePath();
                String newCachePath = c.getMapCachePath();

                if (oldCachePath != null && !oldCachePath.equals(newCachePath)) {
                    // The cache path changed (or was removed). Check if the old path is used by any
                    // OTHER contact.
                    boolean isUsed = false;
                    for (int j = 0; j < contacts.size(); j++) {
                        // Skip the contact we are currently updating (index i)
                        if (i == j)
                            continue;

                        Contact other = contacts.get(j);
                        if (Objects.equals(other.getMapCachePath(), oldCachePath)) {
                            isUsed = true;
                            break;
                        }
                    }

                    // If not used by anyone else, delete the physical file
                    if (!isUsed) {
                        MapImageCache.deleteCacheEntry(oldCachePath);
                    }
                }

                // Update existing contact
                contacts.set(i, c);
                found = true;
                break;
            }
        }

        // If not found, add as new contact
        if (!found) {
            contacts.add(c);
        }

        // Save all contacts to single file
        File target = ContactsPaths.getContactsFile();
        String json = gson.toJson(contacts);
        Files.writeString(target.toPath(), json, StandardCharsets.UTF_8);
    }

    /**
     * Deletes a contact from storage.
     *
     * @param c The contact to delete.
     * @throws IOException If there is an error writing to the file.
     */
    public static void delete(Contact c) throws IOException {
        ContactsPaths.ensureDirectories();
        // Load all existing contacts
        List<Contact> contacts = loadAll();

        // Remove the specified contact
        // We need to find it first to get its cache path
        Contact toRemove = null;
        for (Contact contact : contacts) {
            if (c.getId() != null && !c.getId().isEmpty() && c.getId().equals(contact.getId())) {
                toRemove = contact;
                break;
            }
            // Fallback for migration
            if ((contact.getId() == null || contact.getId().isEmpty()) &&
                    contact.getFirstName().equals(c.getFirstName()) &&
                    contact.getLastName().equals(c.getLastName())) {
                toRemove = contact;
                break;
            }
        }

        if (toRemove != null) {
            contacts.remove(toRemove);

            // Cache cleanup: Check if the removed contact's cache path is used by any
            // REMAINING contact
            String cachePath = toRemove.getMapCachePath();
            if (cachePath != null) {
                boolean isUsed = false;
                for (Contact other : contacts) {
                    if (Objects.equals(other.getMapCachePath(), cachePath)) {
                        isUsed = true;
                        break;
                    }
                }

                if (!isUsed) {
                    MapImageCache.deleteCacheEntry(cachePath);
                }
            }
        }

        // Save all remaining contacts to single file
        File target = ContactsPaths.getContactsFile();
        String json = gson.toJson(contacts);
        Files.writeString(target.toPath(), json, StandardCharsets.UTF_8);
    }

    /**
     * Loads all contacts from storage.
     *
     * @return A list of all contacts, sorted by last name. Returns an empty list if
     *         the file does not exist.
     */
    public static List<Contact> loadAll() {
        File file = ContactsPaths.getContactsFile();
        if (!file.exists()) {
            return new ArrayList<>();
        }

        try {
            String json = Files.readString(file.toPath(), StandardCharsets.UTF_8);
            List<Contact> contacts = gson.fromJson(json, new TypeToken<List<Contact>>() {
            }.getType());

            // Migration: Ensure all loaded contacts have IDs
            boolean modified = false;
            for (Contact c : contacts) {
                if (c.getId() == null || c.getId().isEmpty()) {
                    c.setId(UUID.randomUUID().toString());
                    modified = true;
                }
            }
            if (modified) {
                String updatedJson = gson.toJson(contacts);
                Files.writeString(file.toPath(), updatedJson, StandardCharsets.UTF_8);
            }

            // Sort contacts by last name as in the previous implementation
            contacts.sort(Contact.lastNameComparator());
            return contacts;
        } catch (Exception e) {
            e.printStackTrace();
            // Return empty list if file is corrupted or unreadable
            return new ArrayList<>();
        }
    }

    /**
     * Loads a contact's profile image from the gallery directory.
     * Images are stored relative to the Gallery's images directory to ensure
     * portability when transferring data to a new machine.
     *
     * @param imagePath The relative path to the image (relative to Gallery's images
     *                  directory).
     * @return The loaded {@link BufferedImage}, or {@code null} if the image path
     *         is empty,
     *         the file does not exist, or an error occurs during loading.
     */
    public static BufferedImage loadContactImage(String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) {
            return null;
        }

        try {
            // All contact images are relative to the Gallery's images directory
            Path resolvedPath = ch.hevs.gallery.GalleryPaths.getImagesDir().resolve(imagePath);
            File imageFile = resolvedPath.toFile();
            if (imageFile.exists()) {
                return ImageIO.read(imageFile);
            }
        } catch (IOException e) {
            System.err.println("Failed to load contact image: " + e.getMessage());
        }
        return null;
    }

    /**
     * Generates the map cache path for a contact based on their address
     * coordinates.
     *
     * @param lat Latitude.
     * @param lon Longitude.
     * @return The relative path to the cached map file.
     */
    public static String generateMapCachePath(double lat, double lon) {
        String cacheKey = MapImageCache.generateCacheKey(lat, lon);
        return "cache/" + cacheKey + ".json";
    }

    /**
     * Checks if a map cache file exists for the given path.
     *
     * @param mapCachePath The relative path to the cache file.
     * @return {@code true} if the cache file exists, {@code false} otherwise.
     */
    public static boolean mapCacheExists(String mapCachePath) {
        if (mapCachePath == null || mapCachePath.isEmpty()) {
            return false;
        }
        Path resolvedPath = ContactsPaths.getContactsDir().resolve(mapCachePath);
        return Files.exists(resolvedPath);
    }

    /**
     * Gets the default profile image from resources.
     *
     * @return The default profile {@link BufferedImage}, or {@code null} if not
     *         found.
     */
    public static BufferedImage getDefaultProfileImage() {
        try {
            return ImageIO.read(ContactsStorage.class.getResourceAsStream("/contacts/default_profile.png"));
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Failed to load default profile image from resources: " + e.getMessage());
            return null;
        }
    }
}
