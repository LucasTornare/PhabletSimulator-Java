
package ch.hevs.tradingLens.local_storage;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.util.Map;

/**
 * Cache manager for TradingLens application.
 *
 * <p>
 * Manages caching of API responses to reduce network calls and improve
 * performance. Uses the centralized path management system for file storage.
 * </p>
 * AI has been used to code part of this code.
 */
public class CacheManager {

    private static final Gson gson = new Gson();

    /**
     * Private constructor to prevent instantiation.
     */
    private CacheManager() { }

    /**
     * Checks if cached data exists and is still valid for the given symbol.
     *
     * @param symbol the stock symbol
     * @return true if valid cache exists, false otherwise
     */
    public static boolean isValidCache(String symbol) {
        File cacheFile = TradingLensStorage.getCacheFile(symbol);

        if (!cacheFile.exists()) {
            return false;
        }

        long fileAge = System.currentTimeMillis() - cacheFile.lastModified();
        long maxAgeMillis = ConfigManager.getCacheExpiryHours() * 60 * 60 * 1000L;

        return fileAge < maxAgeMillis;
    }

    /**
     * Reads cached data for the given symbol.
     *
     * @param symbol the stock symbol
     * @param clazz the class type to deserialize to
     * @param <T> the type parameter
     * @return the cached object, or null if not found or invalid
     */
    public static <T> T readCache(String symbol, Class<T> clazz) {
        if (!isValidCache(symbol)) {
            return null;
        }

        File cacheFile = TradingLensStorage.getCacheFile(symbol);

        try (FileReader reader = new FileReader(cacheFile)) {
            return gson.fromJson(reader, clazz);
        } catch (IOException | JsonSyntaxException e) {
            // Cache file corrupted or unreadable, delete it
            if (cacheFile.delete()) {
                System.out.println("Deleted corrupted cache file: " + cacheFile.getName());
            }
            return null;
        }
    }

    /**
     * Writes data to cache for the given symbol.
     *
     * @param symbol the stock symbol
     * @param data the data to cache
     */
    public static void writeCache(String symbol, Object data) {
        File cacheFile = TradingLensStorage.getCacheFile(symbol);

        try (FileWriter writer = new FileWriter(cacheFile)) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            System.err.println("Failed to write cache for " + symbol + ": " + e.getMessage());
        }
    }

    /**
     * Clears the cache file for the given symbol.
     *
     * @param symbol the stock symbol
     */
    public static void clearCache(String symbol) {
        File cacheFile = TradingLensStorage.getCacheFile(symbol);
        if (cacheFile.exists() && !cacheFile.delete()) {
            System.err.println("Failed to delete cache file: " + cacheFile.getName());
        }
    }

    /**
     * Loads cached data as a Map for the given symbol.
     *
     * <p>
     * This method provides compatibility with existing HomePanel code
     * that expects cached data as a Map&lt;String, Object&gt;.
     * </p>
     *
     * @param symbol the stock symbol
     * @return the cached data as a Map, or null if not found or invalid
     */
    public static Map<String, Object> load(String symbol) {
        if (!isValidCache(symbol)) {
            return null;
        }

        File cacheFile = TradingLensStorage.getCacheFile(symbol);

        try (FileReader reader = new FileReader(cacheFile)) {
            Type mapType = new TypeToken<Map<String, Object>>(){}.getType();
            return gson.fromJson(reader, mapType);
        } catch (IOException | JsonSyntaxException e) {
            // Cache file corrupted or unreadable, delete it
            if (cacheFile.delete()) {
                System.out.println("Deleted corrupted cache file: " + cacheFile.getName());
            }
            return null;
        }
    }

    /**
     * Saves data to cache for the given symbol.
     *
     * <p>
     * This method provides compatibility with existing HomePanel code
     * that saves data as Map objects.
     * </p>
     *
     * @param symbol the stock symbol
     * @param data the data to cache (typically a Map)
     */
    public static void save(String symbol, Object data) {
        writeCache(symbol, data);
    }
}