package ch.hevs.tradingLens.services;

import ch.hevs.tradingLens.local_storage.ConfigManager;
import ch.hevs.tradingLens.models.CandleSeries;
import ch.hevs.tradingLens.ui.NotificationManager;
import ch.hevs.tradingLens.utils.HttpUtils;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.swing.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.time.ZoneId;

/**
 * PolygonService fetches historical price/time-series data from the Polygon.io API.
 *
 * <p>
 * This service is specifically designed to retrieve historical stock market data
 * using the Polygon.io API (accessed via your Massive API key). It handles
 * various time periods and automatically calculates proper market trading days,
 * excluding weekends and accounting for market holidays.
 * </p>
 *
 * <p>
 * <strong>Important:</strong> This service is not intended for live quotes or current market info!
 * Use FinnhubService for real-time data instead.
 * </p>
 *
 * <p>
 * The service supports the following time periods with correct market day calculations:
 * </p>
 * <ul>
 *   <li><strong>1D</strong> - Last trading day (5-minute intervals)</li>
 *   <li><strong>5D</strong> - Last 5 trading days (excludes weekends and holidays)</li>
 *   <li><strong>1M</strong> - From 1 month ago to last trading day</li>
 *   <li><strong>3M</strong> - From 3 months ago to last trading day</li>
 *   <li><strong>6M</strong> - From 6 months ago to last trading day</li>
 *   <li><strong>9M</strong> - From 9 months ago to last trading day</li>
 *   <li><strong>1Y</strong> - From 1 year ago to last trading day</li>
 * </ul>
 *
 * <p>
 * API Documentation: <a href="https://polygon.io/docs/stocks/get_v2_aggs_ticker__stocksticker__range__multiplier___timespan___from___to">
 * Polygon.io Aggregates API</a>
 * </p>
 *
 * @author TradingLens Team
 * @version 1.0
 * @since 1.0
 * AI has been used to code part of this code.
 */
public class PolygonService {

    /**
     * Base URL for the Polygon.io aggregates API endpoint.
     */
    private static final String BASE_URL = "https://api.polygon.io/v2/aggs/ticker";

    /**
     * Private constructor to prevent instantiation of utility class.
     * All methods in this class are static.
     */
    private PolygonService() {}

    /**
     * Fetches historical price series for a given stock symbol and time period.
     *
     * <p>
     * This method retrieves historical stock data from the Polygon.io API and
     * returns it as a CandleSeries object containing timestamps and closing prices.
     * All periods are calculated relative to the last trading day, not calendar days.
     * </p>
     *
     * <p>
     * The method handles API key validation, URL encoding, HTTP requests,
     * JSON parsing, and error handling automatically. It also properly calculates
     * trading days by excluding weekends and using appropriate date ranges.
     * </p>
     *
     * @param symbol the stock symbol to fetch data for (e.g., "AAPL", "GOOGL")
     * @param period the time period for historical data. Must be one of:
     *               "1D", "5D", "1M", "3M", "6M", "9M", "1Y"
     * @return CandleSeries containing timestamps and closing prices, or null if an error occurs
     * @throws IllegalArgumentException if the period parameter is invalid
     *
     * @see CandleSeries
     * @see ConfigManager#getPolygonKey()
     */
    public static CandleSeries getHistoricalSeries(String symbol, String period) {
        // Validate API key configuration
        String apiKey = ConfigManager.getPolygonKey();
        if (apiKey == null || apiKey.isEmpty()) {
            showApiKeyErrorDialog();
            return null;
        }

        // Convert UI period string to API-compatible time range
        PeriodRange range = PeriodRange.from(period);
        if (range == null) {
            throw new IllegalArgumentException("Invalid period: " + period +
                    ". Must be one of: 1D, 5D, 1M, 3M, 6M, 9M, 1Y");
        }

        // Encode symbol for URL safety
        String encodedSymbol = URLEncoder.encode(symbol, StandardCharsets.UTF_8);

        // Build API request URL with ISO date format (yyyy-MM-dd)
        String fromDate = range.getFromIso();
        String toDate = range.getToIso();

        // DEBUG: Log the dates being used for debugging period calculations
        System.out.println("🔍 PolygonService: " + symbol + " " + period + " - FROM: " + fromDate + " TO: " + toDate);

        // Add "&limit=50000" to ensure we get all intraday points
        // The default limit is 5000, which causes the chart to cut off early for 1Y/6M/3M periods.
        String url = String.format("%s/%s/range/%d/%s/%s/%s?adjusted=true&sort=asc&limit=50000&apiKey=%s",
                BASE_URL, encodedSymbol,
                range.multiplier, range.timespan, fromDate, toDate, apiKey);

        // DEBUG: Log the full URL (minus API key for security)
        String debugUrl = url.replaceAll("apiKey=[^&]+", "apiKey=***");
        System.out.println("🌐 API URL: " + debugUrl);

        try {
            // Execute HTTP GET request
            String response = HttpUtils.get(url);
            if (response == null || response.trim().isEmpty()) {
                System.out.println("❌ Empty or null response from API");
                return null;
            }

            // Parse JSON response
            JsonObject json = JsonParser.parseString(response).getAsJsonObject();

            if (json.has("results")) {
                // Extract data arrays from API response
                JsonArray resultsArray = json.get("results").getAsJsonArray();

                // Check if the results array is empty
                if (resultsArray.size() == 0) {
                    System.out.println("⚠️ Polygon returned 0 results for " + symbol);
                    // If we are sure that the key is valid (the code has arrived here),
                    // it is often because the ticker is not covered by the plan.
                    return null;
                }

                List<Long> timestamps = new ArrayList<>();
                List<Double> closes = new ArrayList<>();
                List<Double> volumes = new ArrayList<>();

                // DEBUG: Log the number of data points received
                System.out.println("📊 Received " + resultsArray.size() + " data points from API");

                // Process each data point from the API response
                for (int i = 0; i < resultsArray.size(); i++) {
                    JsonObject dataPoint = resultsArray.get(i).getAsJsonObject();

                    // Convert timestamp from milliseconds to seconds (Unix timestamp)
                    long timestampSeconds = dataPoint.get("t").getAsLong() / 1000;

                    // Extract closing price
                    // THIS LINE WAS LIKELY MISSING OR DELETED ACCIDENTALLY
                    double closingPrice = dataPoint.get("c").getAsDouble();

                    // Extract volume
                    double volume = 0;
                    if (dataPoint.has("v")) {
                        volume = dataPoint.get("v").getAsDouble();
                    }

                    timestamps.add(timestampSeconds);
                    closes.add(closingPrice);
                    volumes.add(volume);
                }

                if ("1D".equals(period)) {
                    // Define market opening and closing time in US Eastern Time
                    LocalDate tradingDay = LocalDate.parse(range.getFromIso());

                    // Use US Eastern timezone to get correct market hours
                    ZoneId usEastern = ZoneId.of("America/New_York");
                    long sessionStart = tradingDay.atTime(9, 30)
                            .atZone(usEastern)
                            .toEpochSecond();
                    long sessionEnd = tradingDay.atTime(16, 0)
                            .atZone(usEastern)
                            .toEpochSecond();

                    // Filter data to only include market hours
                    List<Long> filteredTimestamps = new ArrayList<>();
                    List<Double> filteredCloses = new ArrayList<>();
                    List<Double> filteredVolumes = new ArrayList<>(); // ADDED

                    for (int i = 0; i < timestamps.size(); i++) {
                        long timestamp = timestamps.get(i);
                        if (timestamp >= sessionStart && timestamp <= sessionEnd) {
                            filteredTimestamps.add(timestamp);
                            filteredCloses.add(closes.get(i));
                            filteredVolumes.add(volumes.get(i)); // ADDED
                        }
                    }

                    if (!filteredTimestamps.isEmpty()) {
                        timestamps = filteredTimestamps;
                        closes = filteredCloses;
                        volumes = filteredVolumes; // ADDED
                    }

                    // Ensure we have start and end points for proper chart scaling
                    if (timestamps.isEmpty() || timestamps.get(0) > sessionStart) {
                        timestamps.add(0, sessionStart);
                        closes.add(0, closes.isEmpty() ? 0.0 : closes.get(0));
                        volumes.add(0, 0.0); // ADDED
                    }
                    if (timestamps.isEmpty() || timestamps.get(timestamps.size() - 1) < sessionEnd) {
                        timestamps.add(sessionEnd);
                        closes.add(closes.isEmpty() ? 0.0 : closes.get(closes.size() - 1));
                        volumes.add(0.0); // ADDED
                    }

                    System.out.println("🕐 Adjusted 1D data to cover US market hours: " + timestamps.size() + " points.");
                }

                // Apply Market Hours filtering to 5D, 1M and 3M as well to clean up chart
                // This removes pre-market and after-hours data which causes confusing timestamps (like 23:51 or 01:48)
                if ("5D".equals(period) || "1M".equals(period) || "3M".equals(period)) {

                    ZoneId usEastern = ZoneId.of("America/New_York");
                    List<Long> filteredTimestamps = new ArrayList<>();
                    List<Double> filteredCloses = new ArrayList<>();
                    List<Double> filteredVolumes = new ArrayList<>();

                    for (int i = 0; i < timestamps.size(); i++) {
                        long ts = timestamps.get(i);
                        // Convert timestamp to NY time to check hour/minute
                        java.time.ZonedDateTime zdt = java.time.Instant.ofEpochSecond(ts).atZone(usEastern);
                        int hour = zdt.getHour();
                        int minute = zdt.getMinute();

                        // Calculate minutes from start of day (0 to 1439)
                        int minutesOfDay = hour * 60 + minute;

                        // Market Open: 9:30 AM = 570 minutes
                        // Market Close: 4:00 PM = 16:00 = 960 minutes
                        // We keep strictly within [9:30, 16:00]
                        if (minutesOfDay >= 570 && minutesOfDay <= 960) {
                            filteredTimestamps.add(ts);
                            filteredCloses.add(closes.get(i));
                            filteredVolumes.add(volumes.get(i));
                        }
                    }

                    // Replace original lists with filtered ones only if we have data
                    if (!filteredTimestamps.isEmpty()) {
                        timestamps = filteredTimestamps;
                        closes = filteredCloses;
                        volumes = filteredVolumes;
                    }
                }

                // Special handling for 5D period: Filter to keep only the 5 most recent TRADING DAYS
                if ("5D".equals(period)) {
                    // RESTORING THE MISSING CALCULATION OF uniqueDates
                    List<LocalDate> uniqueDates = new ArrayList<>();
                    for (Long ts : timestamps) {
                        LocalDate d = java.time.Instant.ofEpochSecond(ts)
                                .atZone(ZoneId.of("America/New_York"))
                                .toLocalDate();
                        if (!uniqueDates.contains(d)) {
                            uniqueDates.add(d);
                        }
                    }

                    // If more than 5 days, truncate
                    if (uniqueDates.size() > 5) {
                        List<LocalDate> datesToKeep = uniqueDates.subList(uniqueDates.size() - 5, uniqueDates.size());
                        System.out.println("✂️ Truncating 5D data. Keeping dates: " + datesToKeep);

                        List<Long> newTimestamps = new ArrayList<>();
                        List<Double> newCloses = new ArrayList<>();
                        List<Double> newVolumes = new ArrayList<>();

                        for (int i = 0; i < timestamps.size(); i++) {
                            LocalDate d = java.time.Instant.ofEpochSecond(timestamps.get(i))
                                    .atZone(ZoneId.of("America/New_York"))
                                    .toLocalDate();
                            if (datesToKeep.contains(d)) {
                                newTimestamps.add(timestamps.get(i));
                                newCloses.add(closes.get(i));
                                newVolumes.add(volumes.get(i));
                            }
                        }
                        timestamps = newTimestamps;
                        closes = newCloses;
                        volumes = newVolumes;
                    }
                }

                return new CandleSeries(timestamps, closes, volumes);

            } else if (json.has("error")) {
                // Handle API error response
                String errorMessage = json.get("error").getAsString();
                System.err.println("❌ Polygon API error for " + symbol + ": " + errorMessage);
                return null;
            } else {
                // Handle unexpected response format
                System.err.println("❌ Unexpected API response format (no 'results' or 'error' field)");
                return null;
            }

        } catch (Exception e) {
            // Handle any unexpected errors (network issues, JSON parsing, etc.)
            System.err.println("💥 Polygon API request failed for " + symbol + " (" + period + "): " + e.getMessage());

            // Popup: Handling HTTP error 401 (Invalid or unknown API key)
            if (e.getMessage() != null && e.getMessage().contains("HTTP 401")) {
                // Use div with 250px width
                String msg = "<html><div style='width: 250px'>" +
                        "<h3>Invalid Polygon API Key</h3>" +
                        "<p>The API key provided for Polygon/Massive is invalid.</p>" +
                        "<br><p>Please check your <code>config.properties</code> file.</p>" +
                        "</div></html>";
                NotificationManager.getInstance().showError("Polygon Authentication Error", msg);
            }
            // Popup : Handle HTTP 403 (Restricted access to data for a given period)
            else if (e.getMessage() != null && e.getMessage().contains("HTTP 403") && e.getMessage().contains("plan")) {
                // MODIFICATION: Use div with 250px width and break the link
                String msg = "<html><div style='width: 250px'>" +
                        "<h3>Restricted Data Access</h3>" +
                        "<p>Your current Polygon.io API plan does not support the requested timeframe (<b>" + period + "</b>).</p>" +
                        "<br><p>Please check your subscription capabilities.</p>" +
                        "<p>Upgrade at: <span style='color:blue'>polygon.io/pricing</span></p>" +
                        "</div></html>";
                NotificationManager.getInstance().showWarning("Upgrade Required", msg);
            }
            // Popup : Handle HTTP 429 (Too Many Requests)
            else if (e.getMessage() != null && e.getMessage().contains("HTTP 429")) {
                // MODIFICATION: Use div with 250px width
                String msg = "<html><div style='width: 250px'>" +
                        "<h3>API Limit Reached</h3>" +
                        "<p>You have exceeded the maximum number of requests allowed per minute by the free Polygon.io plan (5 req/min).</p>" +
                        "<br><p>Please wait a moment before trying again.</p>" +
                        "</div></html>";
                NotificationManager.getInstance().showWarning("Too Many Requests", msg);
            }
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Shows a user-friendly error dialog when the Polygon API key is missing or invalid.
     */
    private static void showApiKeyErrorDialog() {
        // Retrieve real path, normalize slashes, and split line for display.
        String rawPath = ConfigManager.getConfigFilePath();
        String formattedPath = rawPath.replace("\\", "/")
                .replace("/TradingLens/", "/<br>TradingLens/");

        String errorMessage = String.format(
                "<html><div style='width: 300px;'>"
                        + "<h3>Polygon/Massive API Key Missing</h3>"
                        + "<p>Historical stock data requires a Polygon (Massive) API key to function properly.</p>"
                        + "<br><b>How to fix this issue:</b>"
                        + "<ol>"
                        + "<li>Get your free API key at <a href='https://massive.com/pricing'>massive.com/pricing</a></li>"
                        + "<li>Open your configuration file:<br><code>%s</code></li>"
                        + "<li>Replace <code>PASTE_YOUR_KEY_HERE</code> with your actual API key</li>"
                        + "<li>Save the file and restart TradingLens application</li>"
                        + "</ol>"
                        + "<p>Please refer to the user manual for detailed setup instructions.</p>"
                        + "</div></html>",
                formattedPath
        );

        // USING THE NOTIFICATION MANAGER
        NotificationManager.getInstance().showError("Polygon API Key Required", errorMessage);
    }

    /**
     * Internal utility class that maps UI period strings to API-compatible time ranges.
     *
     * <p>
     * This class encapsulates the logic for converting user-friendly period names
     * (like "1M", "5D") into the specific parameters required by the Polygon.io API.
     * It properly calculates market trading days by excluding weekends and using
     * the last trading day as the end date for all periods.
     * </p>
     *
     * <p>
     * The class automatically calculates appropriate date ranges based on market
     * trading days, ensuring that requests always fetch the correct historical
     * data relative to the last trading day, not calendar days.
     * </p>
     */
    private static class PeriodRange {

        /** API multiplier value (e.g., 1 for "1 day", 5 for "5 minutes") */
        final int multiplier;

        /** API timespan unit ("day", "minute", "hour", etc.) */
        final String timespan;

        /** Start date in ISO-8601 format (yyyy-MM-dd) */
        final String fromIso;

        /** End date in ISO-8601 format (yyyy-MM-dd) */
        final String toIso;

        /**
         * Constructs a new PeriodRange with the specified parameters.
         *
         * @param multiplier the API multiplier value
         * @param timespan the API timespan unit
         * @param fromIso the start date in ISO-8601 format
         * @param toIso the end date in ISO-8601 format
         */
        PeriodRange(int multiplier, String timespan, String fromIso, String toIso) {
            this.multiplier = multiplier;
            this.timespan = timespan;
            this.fromIso = fromIso;
            this.toIso = toIso;
        }

        /**
         * Returns the start date for the API request in ISO-8601 format.
         *
         * @return the "from" date string (yyyy-MM-dd)
         */
        public String getFromIso() {
            return fromIso;
        }

        /**
         * Returns the end date for the API request in ISO-8601 format.
         *
         * @return the "to" date string (yyyy-MM-dd)
         */
        public String getToIso() {
            return toIso;
        }

        /**
         * Calculates the last trading day (excluding weekends).
         *
         * <p>
         * This method finds the most recent weekday that could be a trading day.
         * It does not account for specific holidays, but excludes weekends
         * (Saturday and Sunday). The actual holiday handling is done by the
         * Polygon API which will only return data for actual trading days.
         * </p>
         *
         * @return the last potential trading day
         */
        private static LocalDate getLastTradingDay() {
            LocalDate today = LocalDate.now();

            // DEBUG: Log today's date and day of week for debugging
            System.out.println("📅 Today is: " + today + " (" + today.getDayOfWeek() + ")");

            // If today is Saturday (6) or Sunday (7), go back to Friday
            DayOfWeek dayOfWeek = today.getDayOfWeek();
            if (dayOfWeek == DayOfWeek.SATURDAY) {
                LocalDate result = today.minusDays(1); // Go to Friday
                System.out.println("📅 Saturday -> Using Friday: " + result);
                return result;
            } else if (dayOfWeek == DayOfWeek.SUNDAY) {
                LocalDate result = today.minusDays(2); // Go to Friday
                System.out.println("📅 Sunday -> Using Friday: " + result);
                return result;
            }

            // For weekdays, assume today could be a trading day
            // The API will handle actual holidays by not returning data for those days
            System.out.println("📅 Weekday -> Using today: " + today);
            return today;
        }

        /**
         * Calculates a trading day that's approximately N business days before the given date.
         *
         * <p>
         * This method estimates a start date by going back more calendar days
         * than needed to ensure we capture enough trading days, even accounting
         * for weekends. The actual filtering is done by the API and our truncation logic.
         * </p>
         *
         * @param fromDate the reference date
         * @param businessDaysBack approximate number of business days to go back
         * @return a date that's likely before the target number of business days
         */
        private static LocalDate getApproximateTradingDate(LocalDate fromDate, int businessDaysBack) {
            // Multiply by 1.4 to account for weekends (5/7 ≈ 0.71, so 1/0.71 ≈ 1.4)
            int calendarDaysBack = (int) Math.ceil(businessDaysBack * 1.4);
            return fromDate.minusDays(calendarDaysBack);
        }

        // ... existing code ...
        /**
         * Factory method that creates a PeriodRange from a UI period string.
         *
         * <p>
         * This method maps user-friendly period names to specific API parameters,
         * calculating proper start and end dates based on trading days rather
         * than calendar days. All periods end on the last trading day.
         * </p>
         *
         * <p>
         * <strong>Resolution Strategy (Target: ~225 points):</strong>
         * The multipliers are calculated to target approximately <strong>225 data points</strong>
         * per chart.
         * <br>
         * <em>Note on Constraints:</em> Intraday data (minutes/hours) is often restricted
         * to the last 3-4 months on free API plans. Therefore, periods 6M, 9M, and 1Y
         * default to "Daily" resolution to ensure data integrity, even if the point count
         * varies slightly from the target.
         * </p>
         *
         * <ul>
         *   <li><strong>1D:</strong> 2-minute resolution (~195 points)</li>
         *   <li><strong>5D:</strong> 9-minute resolution (~216 points)</li>
         *   <li><strong>1M:</strong> 35-minute resolution (~234 points)</li>
         *   <li><strong>3M:</strong> 110-minute resolution (~223 points)</li>
         *   <li><strong>6M:</strong> Daily resolution (~126 points - Intraday restricted)</li>
         *   <li><strong>9M:</strong> Daily resolution (~189 points)</li>
         *   <li><strong>1Y:</strong> Daily resolution (~252 points)</li>
         * </ul>
         *
         * @param period the UI period string (e.g., "1D", "5D", "1M")
         * @return a new PeriodRange object, or null if the period is invalid
         */
        public static PeriodRange from(String period) {
            // Calculate the last trading day (end date for all periods)
            LocalDate lastTradingDay = getLastTradingDay();

            switch (period) {

                case "1D":
                    // Target: ~225 points.
                    // Trading day = 390 minutes.
                    // 390 / 225 = 1.73 -> Round to 2 minutes.
                    // Result: ~195 points.
                    System.out.println("🕐 1D period: Requesting 2-minute bars from Polygon for " + lastTradingDay);
                    return new PeriodRange(2, "minute",
                            lastTradingDay.toString(),
                            lastTradingDay.toString());

                case "5D":
                    // Target: ~225 points.
                    // 5 trading days * 390 minutes = 1950 minutes.
                    // 1950 / 225 = 8.66 -> Round to 9 minutes.
                    // Result: ~216 points.
                    LocalDate fiveDaysStart = getApproximateTradingDate(lastTradingDay, 7);
                    System.out.println("📅 5D period: " + fiveDaysStart + " to " + lastTradingDay);
                    return new PeriodRange(9, "minute",
                            fiveDaysStart.toString(),
                            lastTradingDay.toString());

                case "1M":
                    // Target: ~225 points.
                    // ~21 trading days * 390 minutes = 8190 minutes.
                    // 8190 / 225 = 36.4 -> Round to 35 minutes.
                    // Result: ~234 points.
                    LocalDate oneMonthStart = lastTradingDay.minusMonths(1);
                    if (oneMonthStart.getDayOfWeek() == DayOfWeek.SATURDAY) {
                        oneMonthStart = oneMonthStart.minusDays(1);
                    } else if (oneMonthStart.getDayOfWeek() == DayOfWeek.SUNDAY) {
                        oneMonthStart = oneMonthStart.plusDays(1);
                    }
                    System.out.println("📅 1M period: " + oneMonthStart + " to " + lastTradingDay);
                    return new PeriodRange(35, "minute",
                            oneMonthStart.toString(),
                            lastTradingDay.toString());

                case "3M":
                    // Target: ~225 points.
                    // ~63 trading days * 390 minutes = 24570 minutes.
                    // 24570 / 225 = 109.2 -> Round to 110 minutes.
                    // Result: ~223 points.
                    LocalDate threeMonthsStart = lastTradingDay.minusMonths(3);
                    if (threeMonthsStart.getDayOfWeek() == DayOfWeek.SATURDAY) {
                        threeMonthsStart = threeMonthsStart.minusDays(1);
                    } else if (threeMonthsStart.getDayOfWeek() == DayOfWeek.SUNDAY) {
                        threeMonthsStart = threeMonthsStart.plusDays(1);
                    }
                    System.out.println("📅 3M period: " + threeMonthsStart + " to " + lastTradingDay);
                    return new PeriodRange(110, "minute",
                            threeMonthsStart.toString(),
                            lastTradingDay.toString());

                case "6M":
                    // Target: ~225 points.
                    // ~126 trading days.
                    // FIX: Changed from "minute" to "day".
                    // Intraday data (minutes) is often limited to the last 3-4 months on free plans,
                    // causing the chart to stop early (e.g., in September).
                    // Using Daily resolution ensures full data coverage (~126 points).
                    LocalDate sixMonthsStart = lastTradingDay.minusMonths(6);
                    if (sixMonthsStart.getDayOfWeek() == DayOfWeek.SATURDAY) {
                        sixMonthsStart = sixMonthsStart.minusDays(1);
                    } else if (sixMonthsStart.getDayOfWeek() == DayOfWeek.SUNDAY) {
                        sixMonthsStart = sixMonthsStart.plusDays(1);
                    }
                    System.out.println("📅 6M period: " + sixMonthsStart + " to " + lastTradingDay);
                    return new PeriodRange(1, "day",
                            sixMonthsStart.toString(),
                            lastTradingDay.toString());

                case "9M":
                    // Target: ~225 points.
                    // ~189 trading days.
                    // Using "day" resolution gives exactly 189 points.
                    // Close enough to 225 and cleaner than intraday aggregates.
                    LocalDate nineMonthsStart = lastTradingDay.minusMonths(9);
                    if (nineMonthsStart.getDayOfWeek() == DayOfWeek.SATURDAY) {
                        nineMonthsStart = nineMonthsStart.minusDays(1);
                    } else if (nineMonthsStart.getDayOfWeek() == DayOfWeek.SUNDAY) {
                        nineMonthsStart = nineMonthsStart.plusDays(1);
                    }
                    System.out.println("📅 9M period: " + nineMonthsStart + " to " + lastTradingDay);
                    return new PeriodRange(1, "day",
                            nineMonthsStart.toString(),
                            lastTradingDay.toString());

                case "1Y":
                    // Target: ~225 points.
                    // ~252 trading days.
                    // Using "day" resolution gives exactly 252 points.
                    // Very close to the target of 225.
                    LocalDate oneYearStart = lastTradingDay.minusYears(1);
                    if (oneYearStart.getDayOfWeek() == DayOfWeek.SATURDAY) {
                        oneYearStart = oneYearStart.minusDays(1);
                    } else if (oneYearStart.getDayOfWeek() == DayOfWeek.SUNDAY) {
                        oneYearStart = oneYearStart.plusDays(1);
                    }
                    System.out.println("📅 1Y period: " + oneYearStart + " to " + lastTradingDay);
                    return new PeriodRange(1, "day",
                            oneYearStart.toString(),
                            lastTradingDay.toString());

                default:
                    // Return null for invalid period strings
                    System.err.println("❌ Invalid period: " + period);
                    return null;
            }
        }
        }
    }
