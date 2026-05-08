package ch.hevs.tradingLens.local_storage;

import ch.hevs.phablet.util.PhabletPaths;

import java.io.File;
import java.nio.file.Path;

/**
 * Storage utility class for TradingLens application.
 *
 * <p>
 * Provides centralized path management for all TradingLens data files
 * using the Phablet path structure. All files are stored under:
 * </p>
 * AI has been used to code part of this code.
 *
 * <pre>
 * {user.home}/phablet/data/ch/hevs/TradingLens/
 * </pre>
 */
public class TradingLensStorage {

    /** Application folder name for TradingLens */
    public static final String APP_NAME = "TradingLens";

    /** Configuration file name */
    private static final String CONFIG_FILE = "config.properties";

    /** Cache directory name */
    private static final String CACHE_DIR = "cache";

    /**
     * Private constructor to prevent instantiation.
     */
    private TradingLensStorage() { }

    /**
     * Returns the TradingLens application data directory.
     *
     * <p>
     * The directory is created automatically if it does not exist.
     * </p>
     *
     * @return the TradingLens data directory path
     */
    public static Path getDataDir() {
        Path appDir = PhabletPaths.getHevsDataDir().resolve(APP_NAME);

        try {
            java.nio.file.Files.createDirectories(appDir);
        } catch (java.io.IOException e) {
            System.err.println("Failed to create TradingLens data directory: " + appDir);
        }

        return appDir;
    }

    /**
     * Returns the configuration file for TradingLens.
     *
     * @return the config.properties file
     */
    public static File getConfigFile() {
        return getDataDir().resolve(CONFIG_FILE).toFile();
    }

    /**
     * Returns the cache directory for TradingLens.
     *
     * <p>
     * The directory is created automatically if it does not exist.
     * </p>
     *
     * @return the cache directory path
     */
    public static Path getCacheDir() {
        Path cacheDir = getDataDir().resolve(CACHE_DIR);

        try {
            java.nio.file.Files.createDirectories(cacheDir);
        } catch (java.io.IOException e) {
            System.err.println("Failed to create TradingLens cache directory: " + cacheDir);
        }

        return cacheDir;
    }

    /**
     * Returns a cache file for the given symbol.
     *
     * @param symbol the stock symbol (e.g., "AAPL")
     * @return the cache file for the symbol
     */
    public static File getCacheFile(String symbol) {
        return getCacheDir().resolve(symbol + ".json").toFile();
    }
}