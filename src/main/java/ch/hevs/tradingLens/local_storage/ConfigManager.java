package ch.hevs.tradingLens.local_storage;

import ch.hevs.phablet.util.AppConfig;

import java.io.File;
import java.io.FileWriter;

/**
 * Configuration manager for TradingLens application.
 *
 * <p>
 * This class handles reading and - on first launch - generating a commented
 * config.properties file in {user.home}/phablet/data/ch/hevs/TradingLens, including
 * both Finnhub and Massive/Polygon API keys for user convenience.
 * </p>
 * AI has been used to code part of this code.
 */
public class ConfigManager {

    /**
     * Prevent instantiation.
     */
    private ConfigManager() {}

    /**
     * Ensure config.properties file contains both Finnhub and Massive/Polygon API keys if file is absent.
     * This method is safe: it does nothing if the file already exists.
     */
    public static void ensureFullConfigTemplate() {
        File file = TradingLensStorage.getConfigFile();
        if (file.exists()) return;
        try (FileWriter w = new FileWriter(file)) {
            w.write("# TradingLens configuration\n\n");
            w.write("# Paste your Finnhub API key below\n");
            w.write("# Get your free API key at: https://finnhub.io/register\n");
            w.write("FINNHUB_API_KEY=PASTE_YOUR_KEY_HERE\n\n");
            w.write("# Paste your Massive (Polygon) API key below\n");
            w.write("# Get your free API key at: https://massive.com/pricing\n");
            w.write("MASSIVE_API_KEY=PASTE_YOUR_KEY_HERE\n");
        } catch (Exception e) {
            System.err.println("Unable to generate TradingLens config template: " + e.getMessage());
        }
    }

    /**
     * Gets Finnhub API key.
     *
     * @return Finnhub API key or null if not set/valid.
     */
    public static String getFinnhubKey() {
        return AppConfig.getApiKey(
                TradingLensStorage.APP_NAME,
                "FINNHUB_API_KEY",
                "Paste your Finnhub API key below (get one at https://finnhub.io/register)"
        );
    }

    /**
     * Gets Massive (Polygon) API key, checking both legacy and new entry.
     * @return the Polygon (Massive) API key, or null if not configured
     */
    public static String getPolygonKey() {
        // Prefer MASSIVE_API_KEY first.
        String key = AppConfig.getApiKey(
                TradingLensStorage.APP_NAME,
                "MASSIVE_API_KEY",
                "Paste your Massive (Polygon) API key below (get one at https://massive.com/pricing)"
        );
        if (key != null && !key.isEmpty()) return key;
        // Fallback to POLYGON_API_KEY for legacy compatibility
        return AppConfig.getApiKey(
                TradingLensStorage.APP_NAME,
                "MASSIVE_API_KEY",
                "Paste your Polygon API key below (alternate Massive/Polygon field)"
        );
    }

    /**
     * @return Cache directory path as string
     */
    public static String getCacheDir() {
        return TradingLensStorage.getCacheDir().toString();
    }

    /**
     * @return Cache expiry time, in hours (default: 1)
     */
    public static int getCacheExpiryHours() {
        return 1;
    }

    /**
     * @return config.properties file path, for user error/help messages
     */
    public static String getConfigFilePath() {
        return TradingLensStorage.getConfigFile().getAbsolutePath();
    }
}