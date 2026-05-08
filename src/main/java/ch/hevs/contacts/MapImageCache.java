package ch.hevs.contacts;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Provides a persistent cache for map images retrieved from the Google Static
 * Maps API.
 * <p>
 * Cache entries are stored as JSON files containing image data and metadata in
 * a dedicated local directory. This class ensures consistency with
 * {@link ContactsStorage} by utilizing a similar storage path logic within
 * the user's home directory.
 * </p>
 */
public class MapImageCache {

    private static final String CACHE_KEY_PREFIX = "map_";
    private static final String CACHE_FILE_EXTENSION = ".json";
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private static final Path cacheDir = ContactsPaths.getMapCacheDir();

    /**
     * Generates a unique, stable cache key based on latitude and longitude.
     *
     * @param lat The latitude of the map center.
     * @param lon The longitude of the map center.
     * @return A formatted string key (e.g., "map_46.2333_7.3601").
     */
    public static String generateCacheKey(double lat, double lon) {
        // Round to 6 decimal places (~10cm precision) for stable keys
        double factor = Math.pow(10, 6);
        double roundedLat = Math.round(lat * factor) / factor;
        double roundedLon = Math.round(lon * factor) / factor;
        return CACHE_KEY_PREFIX + roundedLat + "_" + roundedLon;
    }

    /**
     * Retrieves a cached map entry for the specified coordinates.
     *
     * @param lat The latitude of the map center.
     * @param lon The longitude of the map center.
     * @return A {@link Map} containing the cache payload (including "image" bytes),
     *         or {@code null} if no valid entry is found or an error occurs.
     */
    public static Map<String, Object> getCacheEntry(double lat, double lon) {
        if (cacheDir == null)
            return null;

        String key = generateCacheKey(lat, lon);
        File cacheFile = cacheDir.resolve(key + CACHE_FILE_EXTENSION).toFile();

        if (!cacheFile.exists()) {
            return null;
        }

        try {
            String jsonContent = Files.readString(cacheFile.toPath());
            @SuppressWarnings("unchecked")
            Map<String, Object> payload = gson.fromJson(jsonContent, Map.class);

            if (isValidPayload(payload)) {
                processImageData(payload);
                return payload;
            }

            // Clean up invalid or corrupted cache file
            Files.deleteIfExists(cacheFile.toPath());

        } catch (IOException | JsonSyntaxException | IllegalArgumentException e) {
            System.err.println("Error reading cache entry for key '" + key + "': " + e.getMessage());
            // Attempt cleanup on error
            try {
                Files.deleteIfExists(cacheFile.toPath());
            } catch (IOException ignored) {
            }
        }

        return null;
    }

    /**
     * Retrieves a cached map entry using the stored relative path.
     *
     * @param relativePath The relative path to the cache file (e.g.,
     *                     "cache/map_....json").
     * @return A {@link Map} containing the cache payload, or {@code null} if not
     *         found or error.
     */
    public static Map<String, Object> getCacheEntryByPath(String relativePath) {
        if (relativePath == null || relativePath.isEmpty()) {
            return null;
        }

        try {
            // "relativePath" is relative to the contacts directory, e.g.
            // "cache/map_....json"
            // We need to resolve it against the contacts directory.
            // PhabletPaths.getHevsDataDir().resolve("contacts") gives us the contacts dir.
            Path contactsDir = ContactsPaths.getContactsDir();
            Path fullPath = contactsDir.resolve(relativePath);
            File cacheFile = fullPath.toFile();

            if (!cacheFile.exists()) {
                return null;
            }

            String jsonContent = Files.readString(cacheFile.toPath());
            @SuppressWarnings("unchecked")
            Map<String, Object> payload = gson.fromJson(jsonContent, Map.class);

            if (isValidPayload(payload)) {
                processImageData(payload);
                return payload;
            } else {
                // Clean up invalid
                Files.deleteIfExists(cacheFile.toPath());
            }

        } catch (IOException | JsonSyntaxException | IllegalArgumentException e) {
            System.err.println("Error reading cache entry for path '" + relativePath + "': " + e.getMessage());
        }
        return null;
    }

    /**
     * Persists a map image to the cache.
     *
     * @param lat        The latitude of the map center.
     * @param lon        The longitude of the map center.
     * @param imageBytes The raw image data to store.
     */
    public static void putCacheEntry(double lat, double lon, byte[] imageBytes) {
        if (cacheDir == null || imageBytes == null || imageBytes.length == 0)
            return;

        String key = generateCacheKey(lat, lon);
        Map<String, Object> payload = new HashMap<>();
        payload.put("image", imageBytes);
        payload.put("lastUpdated", Instant.now().toString());

        File cacheFile = cacheDir.resolve(key + CACHE_FILE_EXTENSION).toFile();

        try (FileWriter writer = new FileWriter(cacheFile)) {
            gson.toJson(payload, writer);
        } catch (IOException e) {
            System.err.println("Failed to write map cache for key '" + key + "': " + e.getMessage());
        }
    }

    /**
     * Deletes a cache entry by its relative path.
     *
     * @param relativePath The relative path to the cache file (e.g.,
     *                     "cache/map_....json").
     * @return {@code true} if deleted or didn't exist, {@code false} on error.
     */
    public static boolean deleteCacheEntry(String relativePath) {
        if (relativePath == null || relativePath.isEmpty()) {
            return true;
        }
        try {
            Path contactsDir = ContactsPaths.getContactsDir();
            Path fullPath = contactsDir.resolve(relativePath);
            Files.deleteIfExists(fullPath);
            return true;
        } catch (IOException e) {
            System.err.println("Failed to delete map cache entry '" + relativePath + "': " + e.getMessage());
            return false;
        }
    }

    /**
     * Validates that the cache payload contains the necessary image data.
     * 
     * @param payload the cache payload map to validate
     * @return true if the payload contains a non-null "image" key
     */
    private static boolean isValidPayload(Map<String, Object> payload) {
        return payload != null && payload.containsKey("image") && payload.get("image") != null;
    }

    /**
     * Converts the image data from the JSON payload into a consistent byte array.
     * Handles Base64 strings and List representations produced by GSON.
     * 
     * @param payload the cache payload map to process
     * @throws IllegalArgumentException if the image data format is unrecognized
     */
    private static void processImageData(Map<String, Object> payload) {
        Object rawImage = payload.get("image");
        byte[] processedBytes = null;

        if (rawImage instanceof String base64) {
            processedBytes = Base64.getDecoder().decode(base64);
        } else if (rawImage instanceof List<?> list) {
            processedBytes = new byte[list.size()];
            for (int i = 0; i < list.size(); i++) {
                Object item = list.get(i);
                if (item instanceof Number num) {
                    processedBytes[i] = num.byteValue();
                }
            }
        } else if (rawImage instanceof byte[] bytes) {
            processedBytes = bytes;
        }

        if (processedBytes == null || processedBytes.length == 0) {
            throw new IllegalArgumentException("Unrecognized or empty image data format in cache.");
        }

        payload.put("image", processedBytes);
    }
}
