package ch.hevs.tradingLens.services;

import ch.hevs.tradingLens.local_storage.CacheManager;
import ch.hevs.tradingLens.local_storage.ConfigManager;
import ch.hevs.tradingLens.models.Quote;
import ch.hevs.tradingLens.models.CandleSeries;
import ch.hevs.tradingLens.ui.NotificationManager;
import ch.hevs.tradingLens.utils.HttpUtils;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonArray;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Service class for interacting with the Finnhub API.
 *
 * <p>
 * Handles all communication with the Finnhub financial data API,
 * including API key validation, caching, and error handling.
 * </p>
 * AI has been used to code part of this code.
 */
public class FinnhubService {

    private static final String BASE_URL = "https://finnhub.io/api/v1";
    private static final Gson gson = new Gson();

    /**
     * Private constructor to prevent instantiation.
     */
    private FinnhubService() { }

    /**
     * Validates that the Finnhub API key is configured.
     *
     * <p>
     * If the API key is missing or not configured, shows an error dialog
     * to the user with instructions on how to configure it.
     * </p>
     *
     * @return true if API key is valid, false otherwise
     */
    public static boolean validateApiKey() {
        String apiKey = ConfigManager.getFinnhubKey();

        if (apiKey == null || apiKey.isEmpty()) {
            showApiKeyErrorDialog();
            return false;
        }

        return true;
    }

    /**
     * Shows an error dialog when the API key is missing.
     */
    private static void showApiKeyErrorDialog() {
        // Retrieve real path, normalize slashes, and split line for display.
        String rawPath = ConfigManager.getConfigFilePath();
        String formattedPath = rawPath.replace("\\", "/")
                .replace("/TradingLens/", "/<br>TradingLens/");

        // Use a div with strict width and formatted path
        String message = String.format(
                "<html><div style='width: 300px;'>" +
                        "<h3>Finnhub API Key Missing</h3>" +
                        "<p>TradingLens requires a Finnhub API key to fetch financial data.</p>" +
                        "<br><b>To configure your API key:</b>" +
                        "<ol>" +
                        "<li>Get a free API key at <a href='https://finnhub.io/register'>finnhub.io/register</a></li>" +
                        "<li>Open the configuration file:<br><code>%s</code></li>" +
                        "<li>Replace <code>PASTE_YOUR_KEY_HERE</code> with your actual API key</li>" +
                        "<li>Save the file and restart TradingLens</li>" +
                        "</ol>" +
                        "<p>Please refer to the user manual for detailed instructions.</p>" +
                        "</div></html>",
                formattedPath
        );

        // USING THE NOTIFICATION MANAGER
        NotificationManager.getInstance().showError("API Key Configuration Required", message);
    }

    /**
     * Fetches current quote data for a stock symbol.
     *
     * <p>
     * First checks the cache for recent data. If cache is invalid or missing,
     * makes a fresh API call and updates the cache.
     * </p>
     *
     * @param symbol the stock symbol (e.g., "AAPL")
     * @return Quote object with current price data, or null if fetch failed
     */
    public static Quote getQuote(String symbol) {
        if (!validateApiKey()) {
            return null;
        }

        // Skip cache for debugging - comment this out later
        // Quote cachedQuote = CacheManager.readCache(symbol, Quote.class);
        // if (cachedQuote != null) {
        //     return cachedQuote;
        // }

        // Fetch from API
        String apiKey = ConfigManager.getFinnhubKey();
        String encodedSymbol = URLEncoder.encode(symbol, StandardCharsets.UTF_8);
        String url = String.format("%s/quote?symbol=%s&token=%s", BASE_URL, encodedSymbol, apiKey);

        System.out.println("🔍 Fetching quote for " + symbol + " from: " + url);

        try {
            String response = HttpUtils.get(url);
            System.out.println("📡 API Response: " + response);

            if (response != null && !response.trim().isEmpty()) {
                // Parse JSON response manually to create Quote object
                JsonObject jsonResponse = JsonParser.parseString(response).getAsJsonObject();

                // Check if we have an error
                if (jsonResponse.has("error")) {
                    System.err.println("❌ API Error: " + jsonResponse.get("error").getAsString());
                    return null;
                }

                // Extract values with better error handling
                double current = getDoubleValue(jsonResponse, "c", 0.0);
                double open = getDoubleValue(jsonResponse, "o", 0.0);
                double high = getDoubleValue(jsonResponse, "h", 0.0);
                double low = getDoubleValue(jsonResponse, "l", 0.0);
                double previousClose = getDoubleValue(jsonResponse, "pc", 0.0);

                System.out.println("💰 Parsed prices - Current: " + current + ", Open: " + open + ", High: " + high);

                // If all values are 0, the market might be closed or symbol invalid
                if (current == 0 && open == 0 && high == 0 && low == 0) {
                    System.out.println("⚠️ All values are 0 - market closed or invalid symbol. Using mock data.");
                    return null;
                }

                Quote quote = new Quote(current, open, high, low, previousClose);

                // Cache the result
                CacheManager.writeCache(symbol, quote);
                return quote;
            }
        } catch (Exception e) {
            System.err.println("Error fetching quote for " + symbol + ": " + e.getMessage());

            // Specific handling for error 401 (Invalid key)
            if (e.getMessage() != null && e.getMessage().contains("HTTP 401")) {
                //Use div with 250px width
                String msg = "<html><div style='width: 250px'>" +
                        "<h3>Invalid Finnhub API Key</h3>" +
                        "<p>The API key provided for Finnhub is invalid.</p>" +
                        "<br><p>Please check your <code>config.properties</code> file.</p>" +
                        "</div></html>";

                // USING THE NOTIFICATION MANAGER
                NotificationManager.getInstance().showError("Finnhub Authentication Error", msg);
            }
            // Specific handling of error 403 (Access denied / Market not included in the free plan)
            else if (e.getMessage() != null && e.getMessage().contains("HTTP 403")) {
                // We try to guess the US ticker by removing the suffix (e.g., ASML.AS -> ASML)
                String usTickerGuess = symbol.contains(".") ? symbol.split("\\.")[0] : symbol;

                // Use div with 250px width
                String msg = String.format("<html><div style='width: 250px'>" +
                        "<h3>Restricted Market Data</h3>" +
                        "<p>Your Finnhub plan does not support data for <b>%s</b>.</p>" +
                        "<p>Free accounts typically only access <b>US Markets</b>.</p>" +
                        "<br><p><b>💡 Solutions:</p></b> 1. Try searching for the US listing instead, if it exists.<br>" +
                        "2. Get the paid API from Finnhub." +
                        "</div></html>", symbol, usTickerGuess);

                // USING THE NOTIFICATION MANAGER
                NotificationManager.getInstance().showWarning("Finnhub Access Restriction", msg);
            }

            e.printStackTrace();
            return null;
        }

        return null;
    }


    /**
     * Fetches historical candle data for a stock symbol.
     *
     * <p>
     * Returns daily candle data for the past month. Uses caching to reduce
     * API calls and improve performance.
     * </p>
     *
     * @param symbol the stock symbol (e.g., "AAPL")
     * @return CandleSeries object with historical data, or null if fetch failed
     */
    public static CandleSeries getCandles(String symbol) {
        if (!validateApiKey()) {
            return null;
        }

        // Try cache first
        String cacheKey = symbol + "_candles";
        CandleSeries cachedCandles = CacheManager.readCache(cacheKey, CandleSeries.class);
        if (cachedCandles != null) {
            return cachedCandles;
        }

        // Fetch from API
        String apiKey = ConfigManager.getFinnhubKey();
        long toTimestamp = System.currentTimeMillis() / 1000;
        long fromTimestamp = toTimestamp - (30 * 24 * 60 * 60); // 30 days ago

        String encodedSymbol = URLEncoder.encode(symbol, StandardCharsets.UTF_8);
        String url = String.format(
                "%s/stock/candle?symbol=%s&resolution=D&from=%d&to=%d&token=%s",
                BASE_URL, encodedSymbol, fromTimestamp, toTimestamp, apiKey
        );

        try {
            String response = HttpUtils.get(url);
            if (response != null && !response.trim().isEmpty()) {
                // Parse JSON response manually to create CandleSeries object
                JsonObject jsonResponse = JsonParser.parseString(response).getAsJsonObject();

                // Check if response has error status
                if (jsonResponse.has("s") && jsonResponse.get("s").getAsString().equals("ok")) {
                    JsonArray timestampsArray = jsonResponse.getAsJsonArray("t");
                    JsonArray closesArray = jsonResponse.getAsJsonArray("c");

                    List<Long> timestamps = new ArrayList<>();
                    List<Double> closes = new ArrayList<>();
                    List<Double> volumes = new ArrayList<>();

                    // Convert JSON arrays to Java lists
                    for (int i = 0; i < timestampsArray.size(); i++) {
                        timestamps.add(timestampsArray.get(i).getAsLong());
                    }

                    // Extract closes and check for volumes if available
                    // Finnhub candle response usually has 'v' array
                    JsonArray volumesArray = jsonResponse.has("v") ? jsonResponse.getAsJsonArray("v") : null;

                    for (int i = 0; i < closesArray.size(); i++) {
                        closes.add(closesArray.get(i).getAsDouble());
                        // Add volume if available, else 0
                        if(volumesArray != null && i < volumesArray.size()) {
                            volumes.add(volumesArray.get(i).getAsDouble());
                        } else {
                            volumes.add(0.0);
                        }
                    }

                    // Constructor call
                    CandleSeries candles = new CandleSeries(timestamps, closes, volumes);

                    if (!candles.isEmpty()) {
                        // Cache the result
                        CacheManager.writeCache(cacheKey, candles);
                        return candles;
                    }
                } else if (jsonResponse.has("error")) {
                    // Handle API limitations gracefully
                    String errorMsg = jsonResponse.get("error").getAsString();
                    System.err.println("API Error: " + errorMsg);
                    return null;
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching candles for " + symbol + ": " + e.getMessage());
            return null;
        }

        return null;
    }

    /**
     * Searches for stock symbols matching the given query.
     *
     * @param query the search query
     * @return JSON response string with search results, or null if search failed
     */
    public static String searchSymbols(String query) {
        if (!validateApiKey()) {
            return null;
        }

        String apiKey = ConfigManager.getFinnhubKey();
        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
        String url = String.format("%s/search?q=%s&token=%s", BASE_URL, encodedQuery, apiKey);

        try {
            return HttpUtils.get(url);
        } catch (Exception e) {
            System.err.println("Error searching symbols for query '" + query + "': " + e.getMessage());
            return null;
        }
    }


    /**
     * Safely extracts a double value from JSON object.
     */
    private static double getDoubleValue(JsonObject json, String key, double defaultValue) {
        try {
            if (json.has(key) && !json.get(key).isJsonNull()) {
                return json.get(key).getAsDouble();
            }
        } catch (Exception e) {
            System.err.println("Error parsing " + key + ": " + e.getMessage());
        }
        return defaultValue;
    }

    /**
     * Fetches intraday candle data for a stock symbol (1-minute intervals).
     *
     * <p>
     * Returns intraday candle data for the current trading day. Uses caching to reduce
     * API calls and improve performance. This method is specifically for "1D" period
     * to get detailed intraday charts.
     * </p>
     *
     * @param symbol the stock symbol (e.g., "AAPL")
     * @return CandleSeries object with intraday data, or null if fetch failed
     */
    public static CandleSeries getIntradayCandles(String symbol) {
        if (!validateApiKey()) {
            return null;
        }

        // Try cache first
        String cacheKey = symbol + "_intraday";
        CandleSeries cachedCandles = CacheManager.readCache(cacheKey, CandleSeries.class);
        if (cachedCandles != null) {
            return cachedCandles;
        }

        // Calculate timestamps for today's trading session
        long currentTime = System.currentTimeMillis() / 1000;
        // Start from market open (approximately 9:30 AM ET = 14:30 UTC)
        long fromTimestamp = currentTime - (8 * 60 * 60); // 8 hours ago to cover full trading day
        long toTimestamp = currentTime;

        String apiKey = ConfigManager.getFinnhubKey();
        String encodedSymbol = URLEncoder.encode(symbol, StandardCharsets.UTF_8);

        // Use "1" for 1-minute resolution
        String url = String.format(
                "%s/stock/candle?symbol=%s&resolution=1&from=%d&to=%d&token=%s",
                BASE_URL, encodedSymbol, fromTimestamp, toTimestamp, apiKey
        );

        System.out.println("🔍 Fetching intraday data for " + symbol + " from: " + url.replaceAll("token=[^&]+", "token=***"));

        try {
            String response = HttpUtils.get(url);
            if (response != null && !response.trim().isEmpty()) {
                JsonObject jsonResponse = JsonParser.parseString(response).getAsJsonObject();

                // Check if response has valid status
                if (jsonResponse.has("s") && jsonResponse.get("s").getAsString().equals("ok")) {
                    JsonArray timestampsArray = jsonResponse.getAsJsonArray("t");
                    JsonArray closesArray = jsonResponse.getAsJsonArray("c");

                    List<Long> timestamps = new ArrayList<>();
                    List<Double> closes = new ArrayList<>();
                    List<Double> volumes = new ArrayList<>();

                    // Convert JSON arrays to Java lists
                    for (int i = 0; i < timestampsArray.size(); i++) {
                        timestamps.add(timestampsArray.get(i).getAsLong());
                    }

                    JsonArray volumesArray = jsonResponse.has("v") ? jsonResponse.getAsJsonArray("v") : null; // ADDED

                    for (int i = 0; i < closesArray.size(); i++) {
                        closes.add(closesArray.get(i).getAsDouble());
                        if(volumesArray != null && i < volumesArray.size()) {
                            volumes.add(volumesArray.get(i).getAsDouble());
                        } else {
                            volumes.add(0.0);
                        }
                    }

                    System.out.println("📊 Received " + timestamps.size() + " intraday data points for " + symbol);

                    // Constructor call
                    CandleSeries candles = new CandleSeries(timestamps, closes, volumes);

                    if (!candles.isEmpty()) {
                        // Cache the result (shorter cache time for intraday data)
                        CacheManager.writeCache(cacheKey, candles);
                        return candles;
                    }
                } else if (jsonResponse.has("s") && jsonResponse.get("s").getAsString().equals("no_data")) {
                    System.out.println("⚠️ No intraday data available for " + symbol + " (market might be closed)");
                    return null; // MODIFIÉ: Plus de mock data
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching intraday data for " + symbol + ": " + e.getMessage());
            return null; // MODIFIÉ: Plus de mock data
        }

        return null; // MODIFIÉ: Plus de mock data
    }

    /**
     * Fetches the company profile to get the real name and currency.
     * Uses cache (key: symbol + "_profile").
     *
     * @param symbol the stock symbol
     * @return A Map containing "name" and "currency", or null if not found
     */
    public static Map<String, String> getCompanyProfile(String symbol) {
        if (!validateApiKey()) return null;

        // 1. Check Cache
        String cacheKey = symbol + "_profile";
        Map cachedMap = CacheManager.readCache(cacheKey, Map.class);
        if (cachedMap != null && cachedMap.containsKey("name")) {
            return cachedMap;
        }

        // 2. Fetch from API
        String apiKey = ConfigManager.getFinnhubKey();
        String encodedSymbol = URLEncoder.encode(symbol, StandardCharsets.UTF_8);
        String url = String.format("%s/stock/profile2?symbol=%s&token=%s", BASE_URL, encodedSymbol, apiKey);

        System.out.println("🔍 Fetching company profile for " + symbol);

        try {
            String response = HttpUtils.get(url);
            if (response != null && !response.trim().isEmpty()) {
                JsonObject json = JsonParser.parseString(response).getAsJsonObject();

                String name = null;
                String currency = "USD"; // Default to USD

                if (json.has("name") && !json.get("name").isJsonNull()) {
                    name = json.get("name").getAsString();
                }

                if (json.has("currency") && !json.get("currency").isJsonNull()) {
                    currency = json.get("currency").getAsString();
                }

                // A. We retrieve the exchange indicated by Finnhub.
                String exchange = "";
                if (json.has("exchange") && !json.get("exchange").isJsonNull()) {
                    exchange = json.get("exchange").getAsString().toUpperCase();
                }

                // B. ADR PROBLEM CORRECTION:
                // Finnhub returns the company's accounting currency (e.g., EUR for LVMH),
                // even for shares listed in New York (LVMUY).
                // HERE, we detect whether the shares are listed on a US stock exchange.
                // If so, we FORCE the currency to “USD” so that the symbol is “$”.
                if (exchange.contains("NASDAQ") ||
                        exchange.contains("NYSE") ||
                        exchange.contains("OTC") ||
                        exchange.contains("CBOE") ||
                        exchange.contains("AMERICAN")) {
                    currency = "USD";
                }

                if (name != null) {
                    // 3. Save to cache
                    java.util.Map<String, String> dataToCache = new java.util.HashMap<>();
                    dataToCache.put("name", name);
                    dataToCache.put("currency", currency);
                    CacheManager.writeCache(cacheKey, dataToCache);

                    return dataToCache;
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching profile for " + symbol + ": " + e.getMessage());
        }

        return null;
    }
}
