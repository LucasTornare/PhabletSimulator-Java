package ch.hevs.tradingLens.facade;

import ch.hevs.tradingLens.local_storage.CacheManager;
import ch.hevs.tradingLens.models.CandleSeries;
import ch.hevs.tradingLens.services.FinnhubService;
import ch.hevs.tradingLens.services.PolygonService;
import ch.hevs.tradingLens.ui.NotificationManager;

import javax.swing.*;
import java.time.Instant;
import java.util.*;

/**
 * MarketDataFacade acts as the single backend for all TradingLens UI panels.
 * All market data requests MUST go through this facade—
 * never call Finnhub/Polygon services or cache directly from the UI.
 * AI has been used to code part of this code.
 */
public class MarketDataFacade {

    private MarketDataFacade() { }

    /**
     * Loads a stock's real-time info (via Finnhub) and historical series (via Polygon),
     * using cache whenever valid, and gracefully merging current price (Finnhub) as the last chart point.
     *
     * @param symbol  Stock symbol (e.g. "AAPL")
     * @param period  Chart period ("1D", "1W", "1M", ...)
     * @return A Map with all needed display values, or null if error
     */
    public static Map<String, Object> loadStockData(String symbol, String period) {
        // 0. RESET POPUP STATE: New loading request starts here
        NotificationManager.getInstance().resetPopupState();

        Map<String, Object> result = new HashMap<>();

        // 1. Try full cache first
        Map<String, Object> cached = CacheManager.load(symbol + "_" + period);
        if (cached != null) {
            // MODIFICATION: Check if "quote" is present. If missing, it's a corrupted/partial cache (e.g. from bad API key).
            // We must discard it to force a new check of the API keys.
            if (cached.containsKey("quote")) {
                result.putAll(cached);
                return result;
            }
        }

        // 2. LIVE DATA: Finnhub for quote
        var quote = FinnhubService.getQuote(symbol);
        // If quote is null, log the error BUT continue.
        if (quote == null) {
            // The error is reported in the console (and via popup), but Polygon is not blocked from continuing.
            System.err.println("Failed to load real-time data for " + symbol + ". Continuing to chart...");
        } else {
            // If quote exists, prepare the map and add it to the result IMMEDIATELY
            Map<String, Object> quoteMap = new LinkedHashMap<>();
            quoteMap.put("c", quote.current);
            quoteMap.put("o", quote.open);
            quoteMap.put("h", quote.high);
            quoteMap.put("l", quote.low);
            quoteMap.put("pc", quote.previousClose);
            result.put("quote", quoteMap);
        }


        result.put("symbol", symbol);

        // We only attempt to retrieve the full name if the ‘quote’ was successful.
        // If ‘quote’ is null (e.g., Finnhub key missing), a popup has already been displayed by getQuote().
        // This avoids calling getCompanyName(), which would unnecessarily display the same popup again.
        String companyName = null;
        String currency = "USD"; // Default currency

        if (quote != null) {
            Map<String, String> profile = FinnhubService.getCompanyProfile(symbol);
            if (profile != null) {
                companyName = profile.get("name");
                if (profile.containsKey("currency")) {
                    currency = profile.get("currency");
                }
            }
        }
        // If null, the default symbol is used
        result.put("companyName", companyName != null ? companyName : symbol);
        result.put("currency", currency);

        // 3. HISTORICAL DATA: Always use Polygon (even for 1D, it will not work because of free plan API)
        System.out.println("🔍 Using Polygon for " + period + " historical data");
        CandleSeries historic = PolygonService.getHistoricalSeries(symbol, period);

        boolean hasHist = (historic != null && !historic.isEmpty());


        if (quote == null && !hasHist && !NotificationManager.getInstance().wasPopupShown()) {
            // On vérifie si le symbole contient un point (ex: .PA, .AS), signe d'un marché non-US
            if (symbol.contains(".")) {
                String msg = "<html><body style='width: 300px'>" +
                        "<h3>Data Unavailable</h3>" +
                        "<p>Unable to fetch data for <b>" + symbol + "</b>.</p>" +
                        "<p>Note: Free API plans (Polygon/Finnhub) often restrict access to <b>non-US markets</b>.</p>" +
                        "</body></html>";
                NotificationManager.getInstance().showWarning("Market Data Restricted", msg);
            }
        }

        List<Double> prices = new ArrayList<>();
        List<Long> tss = new ArrayList<>();
        double totalVolume = 0;

        if (hasHist) {
            prices.addAll(historic.closes);
            tss.addAll(historic.timestamps);
            totalVolume = historic.getTotalVolume();
        }

        // 4. Chart: append the current Finnhub price as last point IF different (not a duplicate)
        // We check that ‘quote’ is not null before using it.
        if (quote != null) {
            if (!prices.isEmpty()) {
                double last = prices.get(prices.size() - 1);
                if (Math.abs(last - quote.current) > 0.0001) {
                    prices.add(quote.current);
                    tss.add(Instant.now().getEpochSecond());
                }
            } else {
                prices.add(quote.current);
                tss.add(Instant.now().getEpochSecond());
            }
        }

        // --- INTELLIGENT ERROR MANAGEMENT ---

        // Case 1: No data at all (No Quote, No History)
        if (quote == null && prices.isEmpty()) {

            // If a technical popup has already been displayed (e.g., Missing Key, 401, 429), no further information is provided.
            if (NotificationManager.getInstance().wasPopupShown()) {
                return null;
            }

            // Case 2: Symbol with a “.” (e.g., TTE.PA, ASML.AS) -> This is likely a geographic restriction
            // because free plans (Finnhub/Polygon) often block these markets.
            if (symbol.contains(".")) {
                //Use div with 250px width
                String msg = "<html><div style='width: 250px'>" +
                        "<h3>Restricted Market Data</h3>" +
                        "<p>Unable to retrieve data for <b>" + symbol + "</b>.</p>" +
                        "<br><p><b>Why?</b> </p> Check that you have spelled the symbol correctly. </p> Free API plans usually only support <b>US Markets</b>.</p>" +
                        "<p>Symbols with extensions (like .PA, .AS) are often restricted.</p>" +
                        "</div></html>";
                NotificationManager.getInstance().showWarning("Data Unavailable", msg);
            }
            // Case 3: Symbol without “.” (e.g., KJSVBKJSD) -> This is likely a typing error.
            else {
                // Use div with 250px width
                String msg = "<html><div style='width: 250px'>" +
                        "<h3>Symbol Not Found</h3>" +
                        "<p>Unable to retrieve data for '<b>" + symbol + "</b>'.</p>" +
                        "<br><p>Please check the spelling.</p>" +
                        "</div></html>";
                NotificationManager.getInstance().showWarning("Data Not Found", msg);
            }

            return null;
        }

        result.put("chartSeries", prices);
        result.put("chartTimes", tss);
        result.put("totalVolume", totalVolume); // Put volume in the map

        result.put("lastUpdated", Instant.now().toString());

        // 5. Save to cache
        // MODIFICATION: We only save if we have successfully retrieved BOTH history AND quote.
        // If quote is missing (e.g. wrong API key), we do not save, so we retry next time.
        if (historic != null && quote != null) {
            CacheManager.save(symbol + "_" + period, result);
        }

        return result;
    }

    /**
     * Invalidates cache for a stock+period (for "Update Data" action).
     */
    public static void invalidateCache(String symbol, String period) {
        CacheManager.clearCache(symbol + "_" + period);
    }

    /**
     * Get a user-friendly error message for missing keys.
     */
    public static String getApiKeysStatus() {
        StringBuilder sb = new StringBuilder();
        boolean finnhub  = ch.hevs.tradingLens.local_storage.ConfigManager.getFinnhubKey() != null;
        boolean polygon  = ch.hevs.tradingLens.local_storage.ConfigManager.getPolygonKey() != null;
        if (finnhub && polygon) return null;
        if (!finnhub) sb.append("• Finnhub API key missing.<br>");
        if (!polygon) sb.append("• Polygon/Massive API key missing.<br>");
        sb.append("Please follow the user manual to configure your API keys in <code>config.properties</code>.<br>");
        return "<html>" + sb.toString() + "</html>";
    }

    private static void showError(String msg) {
        // USING THE NOTIFICATION MANAGER
        NotificationManager.getInstance().showError("TradingLens Error", msg);
    }
}