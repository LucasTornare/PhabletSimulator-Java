package ch.hevs.phablet.util;

import java.io.*;
import java.util.Properties;

/**
 * Utility class responsible for loading and managing application-specific configuration files.
 *
 * <p>
 * Each Phablet application (FocusForest, TradingLens, Gallery, etc.) has its own configuration file,
 * stored in the user's local data directory.
 * </p>
 *
 * <p>
 * The configuration file is automatically created on first access if it does not exist.
 * This design is intentionally simple and beginner-friendly: users only need to open
 * a text file and paste their API key(s).
 * </p>
 *
 * <p>
 * Example configuration file location:
 * </p>
 *
 * <pre>
 * {user.home}/phablet/data/ch/hevs/focusForest/config.properties
 * </pre>
 *
 * <p>
 * Example file content:
 * </p>
 *
 * <pre>
 * GROQ_API_KEY=PASTE_YOUR_KEY_HERE
 * </pre>
 */
public final class AppConfig {

    /**
     * Private constructor to prevent instantiation.
     */
    private AppConfig() { }

    /**
     * Returns the API key for a given application and service.
     *
     * <p>
     * This method loads (and if missing, creates) the configuration file associated
     * with the specified application folder. It looks up the property name
     * provided by {@code apiKeyPropertyName} and returns its value, or {@code null}
     * if the value is missing, empty, or still set to the placeholder.
     * </p>
     *
     * <p>
     * If the config file does not exist, it is created automatically with a helpful
     * comment and a placeholder value. This ensures the user knows which API key to paste.
     * </p>
     *
     * <p>
     * Example usage:
     * </p>
     *
     * <pre>
     *   // To get Finnhub API key from TradingLens app config
     *   String key = AppConfig.getApiKey("TradingLens", "FINNHUB_API_KEY", "Paste your Finnhub API key below");
     *
     *   // To get Groq API key from FocusForest app config
     *   String key = AppConfig.getApiKey("focusForest", "GROQ_API_KEY", "Paste your Groq API key below");
     * </pre>
     *
     * @param appFolderName        the name of the application folder (e.g. "focusForest", "TradingLens")
     * @param apiKeyPropertyName   the property name as stored in the config file (e.g. "FINNHUB_API_KEY")
     * @param helpComment          a helpful comment for users (will appear in the config file header)
     * @return the API key, or {@code null} if not configured or not valid
     */
    public static String getApiKey(String appFolderName, String apiKeyPropertyName, String helpComment) {
        Properties props = loadOrCreateConfigWithKey(appFolderName, apiKeyPropertyName, helpComment);

        String key = props.getProperty(apiKeyPropertyName);
        if (key == null) {
            return null;
        }

        key = key.trim();
        if (key.isEmpty() || key.equals("PASTE_YOUR_KEY_HERE")) {
            return null;
        }
        return key;
    }

    /**
     * Loads the configuration file for the given application, and ensures the given API key property exists.
     *
     * <p>
     * If the configuration file does not exist, it is created automatically
     * with a default template, including the specified API key property and helpful comment.
     * </p>
     *
     * @param appFolderName        the application folder name (e.g. "focusForest", "TradingLens")
     * @param apiKeyPropertyName   the API key property name (e.g. "FINNHUB_API_KEY")
     * @param helpComment          an explanatory comment for the config header (may be null or blank)
     * @return a {@link Properties} object containing the configuration values (may be empty if just created)
     */
    private static Properties loadOrCreateConfigWithKey(String appFolderName, String apiKeyPropertyName, String helpComment) {
        Properties props = new Properties();
        File configFile = getConfigFile(appFolderName);

        if (!configFile.exists()) {
            createDefaultConfigFile(configFile, appFolderName, apiKeyPropertyName, helpComment);
            return props;
        }

        try (FileInputStream fis = new FileInputStream(configFile)) {
            props.load(fis);
        } catch (IOException e) {
            // Configuration errors are silently ignored
            // The application will fall back to default behavior
        }

        return props;
    }

    /**
     * Returns the configuration file for a given application.
     *
     * <p>
     * The config file is always named {@code config.properties} and located
     * inside each application's data directory.
     * </p>
     *
     * @param appFolderName the name of the application folder
     * @return the configuration file
     */
    private static File getConfigFile(String appFolderName) {
        File hevsDir = PhabletPaths.getHevsDataDir().toFile();
        File appDir = new File(hevsDir, appFolderName);
        return new File(appDir, "config.properties");
    }

    /**
     * Creates a default configuration file with a given API key property and comment.
     *
     * <p>
     * The parent directory is created if it does not already exist.
     * The helpful comment helps the user know what API key is needed and (optionally) where to get it.
     * </p>
     *
     * @param file                 the configuration file to create
     * @param appFolderName        the application folder name
     * @param apiKeyPropertyName   the API key property name (will appear as KEY=...)
     * @param helpComment          the comment to include (may be null or blank)
     */
    private static void createDefaultConfigFile(File file, String appFolderName, String apiKeyPropertyName, String helpComment) {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("# " + appFolderName + " configuration\n");
            if (helpComment != null && !helpComment.isBlank()) {
                writer.write("# " + helpComment + "\n");
            }
            writer.write(apiKeyPropertyName + "=PASTE_YOUR_KEY_HERE\n");
        } catch (IOException ignored) {
            // Fails silently, fallback to default
        }
    }

}