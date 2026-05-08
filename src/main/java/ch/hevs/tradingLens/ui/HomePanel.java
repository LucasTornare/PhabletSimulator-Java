package ch.hevs.tradingLens.ui;

import ch.hevs.tradingLens.TradingLensPanel;
import ch.hevs.tradingLens.models.CandleSeries;
import ch.hevs.tradingLens.facade.MarketDataFacade;
import ch.hevs.tradingLens.ui.components.SimpleLineChart;
import ch.hevs.tradingLens.ui.NotificationManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

/**
 * Home panel for the TradingLens application.
 *
 * <p>
 * Displays stock information including current price, charts, and market statistics.
 * This panel serves as the main dashboard for viewing detailed stock information,
 * using only the MarketDataFacade for all backend access.
 * </p>
 * AI has been used to code part of this code.
 */
public class HomePanel extends JPanel {

    private final TradingLensPanel parent;
    private final SimpleLineChart chart;
    private final JLabel lblCompanyName;
    private final JLabel lblTicker;
    private final JLabel lblPrice;
    private final JLabel lblChange;
    private final JLabel lblOpen, lblHigh, lblVolume;
    private final JLabel lblLastUpdate;
    private final JPanel periodButtonsPanel;
    private final JTextField searchField;

    private String currentSymbol = "GOOGL";
    private String currentPeriod = "1Y"; //Period displayed by default upon opening

    /**
     * Constructs a new HomePanel with the specified parent.
     *
     * @param parent The main TradingLens panel that contains this HomePanel.
     */
    public HomePanel(TradingLensPanel parent) {
        this.parent = parent;

        // Try to retrieve the last symbol accessed from the cache
        java.util.Map<String, String> lastViewed = ch.hevs.tradingLens.local_storage.CacheManager.readCache("last_viewed", java.util.Map.class);
        if (lastViewed != null && lastViewed.containsKey("symbol")) {
            currentSymbol = lastViewed.get("symbol");
        }

        setLayout(new BorderLayout(0, 12));
        setBackground(new Color(245, 245, 247));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Main card container
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // TOP: Company name & Symbol
        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setOpaque(false);

        // Displays Company Name
        lblCompanyName = new JLabel("-");
        lblCompanyName.setFont(new Font("SansSerif", Font.BOLD, 18));

        // Displays Ticker Symbol
        lblTicker = new JLabel(currentSymbol);
        lblTicker.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblTicker.setForeground(Color.GRAY);

        topSection.add(lblCompanyName); // Added Company Name first
        topSection.add(Box.createVerticalStrut(4));
        topSection.add(lblTicker);      // Added Ticker second

        card.add(topSection, BorderLayout.NORTH);

        // PRICE ROW
        JPanel priceRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        priceRow.setOpaque(false);

        lblPrice = new JLabel("—");
        lblPrice.setFont(new Font("SansSerif", Font.BOLD, 32));
        priceRow.add(lblPrice);

        lblChange = new JLabel("-");
        lblChange.setOpaque(true);
        lblChange.setBackground(new Color(220, 255, 230));
        lblChange.setForeground(new Color(0, 120, 40));
        lblChange.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblChange.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        priceRow.add(lblChange);

        // --- ORGANIZATION OF THE TRADINGLENS HOME PAGE ---
        // Create a vertical container that stacks elements one below the other
        // without allowing them to overlap.
        
        JPanel mainContentStack = new JPanel();
        mainContentStack.setLayout(new BoxLayout(mainContentStack, BoxLayout.Y_AXIS));
        mainContentStack.setOpaque(false);

        // 1. Add the price (left-aligned)
        priceRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, priceRow.getPreferredSize().height));
        priceRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainContentStack.add(priceRow);
        
        mainContentStack.add(Box.createVerticalStrut(10)); // Small space between the price and the buttons

        // 2. Add Boutons
        periodButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        periodButtonsPanel.setOpaque(false);
        periodButtonsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        // Forces the button panel to keep its natural size (do not collapse)
        periodButtonsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        String[] periods = {"1D", "5D", "1M", "3M", "6M", "9M", "1Y"};
        for (String period : periods) {
            JButton btn = createPeriodButton(period);
            periodButtonsPanel.add(btn);
        }
        mainContentStack.add(periodButtonsPanel);

        mainContentStack.add(Box.createVerticalStrut(0)); // Space between the buttons and the graph

        // 3. Add the graph
        chart = new SimpleLineChart();
        // Here, setPreferredSize will serve as a guideline, but the layout will adjust it as best as possible.
        chart.setPreferredSize(new Dimension(400, 400));
        chart.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Add the graph directly
        mainContentStack.add(chart);

        // Add everything to the center of the “card.”
        card.add(mainContentStack, BorderLayout.CENTER);

        // STATS PANEL
        JPanel stats = new JPanel(new GridLayout(3, 1, 0, 8));
        stats.setOpaque(false);
        stats.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        lblOpen = new JLabel("Open: —");
        lblOpen.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblHigh = new JLabel("High: —");
        lblHigh.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblVolume = new JLabel("Volume: —");
        lblVolume.setFont(new Font("SansSerif", Font.PLAIN, 14));

        stats.add(lblOpen);
        stats.add(lblHigh);
        stats.add(lblVolume);

        // LAST UPDATE LABEL
        lblLastUpdate = new JLabel("Last update: —");
        lblLastUpdate.setFont(new Font("SansSerif", Font.PLAIN, 10));
        lblLastUpdate.setForeground(Color.GRAY);

        JPanel statsPanel = new JPanel(new BorderLayout());
        statsPanel.setOpaque(false);
        statsPanel.add(stats, BorderLayout.CENTER);
        statsPanel.add(lblLastUpdate, BorderLayout.EAST);

        card.add(statsPanel, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);

        // BOTTOM SECTION
        JPanel bottomSection = new JPanel(new BorderLayout(0, 8));
        bottomSection.setOpaque(false);

        JButton btnUpdate = new JButton("Update Data");
        btnUpdate.setBackground(new Color(0, 122, 255));
        btnUpdate.setForeground(Color.WHITE);
        btnUpdate.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnUpdate.setFocusPainted(false);
        btnUpdate.setBorderPainted(false);
        btnUpdate.setPreferredSize(new Dimension(0, 44));
        btnUpdate.addActionListener(e -> refreshData());
        bottomSection.add(btnUpdate, BorderLayout.NORTH);

        // SEARCH SECTION
        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setOpaque(false);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        searchField = new JTextField();
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        searchField.setPreferredSize(new Dimension(0, 40));
        searchField.setText("e.g. GOOGL, NVDA, AAPL...");
        searchField.setForeground(Color.GRAY);

        // Add focus listeners for placeholder text
        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (searchField.getText().equals("e.g. GOOGL, NVDA, AAPL...")) {
                    searchField.setText("");
                    searchField.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("e.g. GOOGL, NVDA, AAPL...");
                    searchField.setForeground(Color.GRAY);
                }
            }
        });

        // Add mouse listener to navigate to search page when clicked
        searchField.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                parent.navigate("SEARCH");
            }
        });

        // Add action listener for when user presses Enter
        searchField.addActionListener(e -> {
            String text = searchField.getText().trim();
            if (!text.isEmpty() && !text.equals("e.g. GOOGL, NVDA, AAPL...")) {
                parent.showStockDetail(text.toUpperCase());
            } else {
                parent.navigate("SEARCH");
            }
        });

        searchPanel.add(searchField, BorderLayout.CENTER);
        bottomSection.add(searchPanel, BorderLayout.SOUTH);

        add(bottomSection, BorderLayout.SOUTH);

        // Initial data load
        // We use refreshData() instead of loadStock() to force a cache clear.
        // This ensures that the app verifies if the API keys are valid (or have been corrected)
        // at every startup by forcing a fresh network request, preventing the "stuck on Loading" issue.
        SwingUtilities.invokeLater(this::refreshData);
    }

    /**
     * Creates a period selection button with proper styling.
     *
     * @param period the period string to display on the button
     * @return configured JButton for period selection
     */
    private JButton createPeriodButton(String period) {
        JButton btn = new JButton(period);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btn.setBackground(period.equals(currentPeriod) ? new Color(0, 122, 255) : Color.WHITE);
        btn.setForeground(period.equals(currentPeriod) ? Color.WHITE : Color.BLACK);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        btn.addActionListener(e -> {
            currentPeriod = period;
            updatePeriodButtons();
            loadStock(currentSymbol, currentPeriod);
        });
        return btn;
    }

    /**
     * Updates the visual state of period buttons to reflect the current selection.
     */
    private void updatePeriodButtons() {
        for (Component comp : periodButtonsPanel.getComponents()) {
            if (comp instanceof JButton btn) {
                boolean selected = btn.getText().equals(currentPeriod);
                btn.setBackground(selected ? new Color(0, 122, 255) : Color.WHITE);
                btn.setForeground(selected ? Color.WHITE : Color.BLACK);
            }
        }
    }

    /**
     * Loads stock data for the specified symbol using the currently selected period.
     * Keeps the active period context when switching stocks.
     *
     * @param symbol the stock symbol to fetch (e.g., "GOOGL")
     */
    public void loadStock(String symbol) {
        loadStock(symbol, this.currentPeriod);
    }

    /**
     * Loads stock data for the specified symbol and period via the MarketDataFacade class.
     *
     * <p>
     * This method handles API key validation, sets loading states, and updates
     * the UI with the fetched data. All network operations are performed on
     * a background thread to avoid blocking the UI.
     * </p>
     *
     * @param symbol the stock symbol to load data for
     * @param symbol the stock symbol to fetch (e.g., "GOOGL")
     * @param period the time period for data (e.g., "1D", "5D", ...)
     */
    public void loadStock(String symbol, String period) {
        this.currentSymbol = symbol;
        this.currentPeriod = period;

        System.out.println("🚀 Loading stock data: " + symbol + " (Period: " + period + ")");

        // Set visual "Loading..." indicators immediately so the user knows something is happening.
        setLoadingState();

        // THREADING EXPLANATION:
        // Network requests (API calls) are slow. If we run them on the main UI thread,
        // the application will "freeze" and stop responding to clicks.
        // Solution: Run data loading in a separate background thread.
        new Thread(() -> {
            
            // 1. Heavy lifting (Network/Disk I/O) happens here (Background Thread)
            Map<String, Object> stockData = MarketDataFacade.loadStockData(symbol, period);
            
            if (stockData == null) {
                // 2. UI Updates MUST happen on the Event Dispatch Thread (SwingUtilities)
                SwingUtilities.invokeLater(this::showErrorData);
                return;
            }

            // 3. Update the UI with the fresh data (Back to UI Thread)
            SwingUtilities.invokeLater(() -> updateFromData(stockData));
        }).start();
    }

    /**
     * Refreshes the current stock data by clearing the cache.
     *
     * <p>
     * This method forces a fresh API call by clearing the cached data
     * for the current symbol and period combination.
     * </p>
     */
    private void refreshData() {
        // Clear cache for this specific symbol and period to force fresh data
        MarketDataFacade.invalidateCache(currentSymbol, currentPeriod);

        // DEBUG: Log what we're refreshing
        System.out.println("🔄 Refreshing data for: " + currentSymbol + " - " + currentPeriod);

        loadStock(currentSymbol, currentPeriod);
    }

    /**
     * Sets the UI to loading state with appropriate visual indicators.
     */
    private void setLoadingState() {
        chart.setLoading(true);
        lblCompanyName.setText("Loading...");// Update company name label
        lblTicker.setText(currentSymbol);    // Update ticker label
        lblPrice.setText("Loading...");
        lblChange.setText("...");
        lblChange.setBackground(new Color(240, 240, 240));
        lblChange.setForeground(Color.GRAY);
        lblOpen.setText("Open: —");
        lblHigh.setText("High: —");
        lblVolume.setText("Volume: —");
        lblLastUpdate.setText("");
    }

    /**
     * Updates the UI with data received from the MarketDataFacade class.
     *
     * @param data Map containing stock data including quote and chart series
     */
    private void updateFromData(Map<String, Object> data) {
        String symbol = (String) data.getOrDefault("symbol", currentSymbol);
        // Retrieve the real action name sent by the Facade
        String name = (String) data.getOrDefault("companyName", symbol);

        // Retrieve currency (default to USD if missing)
        String currencyCode = (String) data.getOrDefault("currency", "USD");
        String currencySymbol = getCurrencySymbol(currencyCode);


        // Save the symbol as “last viewed” in the cache
        // We use a specific file “last_viewed.json” via the CacheManager
        java.util.Map<String, String> lastViewed = new java.util.HashMap<>();
        lastViewed.put("symbol", symbol);
        ch.hevs.tradingLens.local_storage.CacheManager.writeCache("last_viewed", lastViewed);

        // Label update
        lblCompanyName.setText(name);   // Displays the company name, e.g., “Alphabet Inc” or “Apple Inc” in bold dark
        lblTicker.setText(symbol);      // Displays the symbol e.g.,  "GOOGL" ou "AAPL" in grey

        // Process quote data for current price information
        Map<String,Object> q = (Map<String,Object>) data.get("quote");
        if (q != null) {
            double curr = ((Number) q.getOrDefault("c", 0)).doubleValue();
            double open = ((Number) q.getOrDefault("o", 0)).doubleValue();
            double high = ((Number) q.getOrDefault("h", 0)).doubleValue();
            double changePct = 0.0; // Percentage calculation based on the chart period (first point vs. last point)


            // Variable to add “(1D)” if we are in fallback mode over a long period
            String perfSuffix = "";

            // We retrieve the data from the graph
            List<Double> seriesData = (List<Double>) data.get("chartSeries");

            // We check if the size is > 1.
            // If the size is 1, it means that Polygon did not return anything (there is only the point added manually by the Facade using the Finnhub API).
            // In this case, (Last - First) would give 0. So we move on to the “else” to use the fallback.
            if (seriesData != null && seriesData.size() > 1) {
                // Polygon data available: compare last point VS first point of the chart
                double firstPrice = seriesData.get(0);
                double lastPrice = seriesData.get(seriesData.size() - 1);

                if (firstPrice != 0) {
                    changePct = ((lastPrice - firstPrice) / firstPrice) * 100.0;
                }
            } else {
                // Fallback : 1D without intraday OR other periods failing -> Use standard Daily Change
                // (Current Price VS Previous Close)
                double prev = ((Number) q.getOrDefault("pc", curr)).doubleValue();
                changePct = prev == 0 ? 0 : (curr - prev) / prev * 100.0;

                // If the daily performance (fallback) is used BUT the user has requested
                // a period other than “1D” (e.g., “1Y”), this is indicated visually.
                if (!"1D".equals(currentPeriod)) {
                    perfSuffix = " (1D)";
                }
            }

            lblPrice.setText(String.format("%s%.2f", currencySymbol, curr));
            lblOpen.setText(String.format("Open: %s%.2f", currencySymbol, open));
            lblHigh.setText(String.format("High: %s%.2f", currencySymbol, high));
            lblChange.setText(String.format("%+.2f%%%s", changePct, perfSuffix));

            // Set color based on positive/negative change
            if (changePct >= 0) {
                lblChange.setBackground(new Color(220, 255, 230));
                lblChange.setForeground(new Color(0, 120, 40));
            } else {
                lblChange.setBackground(new Color(255, 230, 230));
                lblChange.setForeground(new Color(180, 0, 0));
            }
            // MODIFIED: Retrieve total volume from data map and format it
            if (data.containsKey("totalVolume")) {
                double vol = ((Number) data.get("totalVolume")).doubleValue();
                lblVolume.setText("Volume: " + formatVolume(vol));
            } else {
                lblVolume.setText("Volume: —");
            }
        }

        // Update the chart with historical price data
        List<Double> chartValues = (List<Double>) data.get("chartSeries");
        Object chartTimesObj = data.get("chartTimes");

        if (chartValues != null && !chartValues.isEmpty() && chartTimesObj != null) {
            List<Long> chartTimes = new ArrayList<>();

            // Handle both Double and Long timestamp formats from cache/API
            if (chartTimesObj instanceof List) {
                List<?> rawTimes = (List<?>) chartTimesObj;
                for (Object time : rawTimes) {
                    if (time instanceof Double) {
                        chartTimes.add(((Double) time).longValue());
                    } else if (time instanceof Long) {
                        chartTimes.add((Long) time);
                    } else if (time instanceof Number) {
                        chartTimes.add(((Number) time).longValue());
                    }
                }
            }

            if (!chartTimes.isEmpty() && chartTimes.size() == chartValues.size()) {
                // Pass null as the third argument (volumes)
                // The chart component doesn't need the individual volume bars, only the price line.
                CandleSeries candleSeries = new CandleSeries(chartTimes, chartValues, null);
                chart.setData(candleSeries, currentPeriod);
            } else {
                chart.setErrorMessage("No chart data.");
            }
        } else {
            chart.setErrorMessage("No chart data.");
        }

        // Update last update timestamp
        String lastTs = (String)data.get("lastUpdated");
        if (lastTs != null && !lastTs.isEmpty()) {
            lblLastUpdate.setText("Last update: " + lastTs.replace("T", " ").replace("Z", ""));
        } else {
            lblLastUpdate.setText("");
        }
    }

    /**
     * Helper to format volume numbers (e.g. 1.2M, 500k)
     */
    private String formatVolume(double volume) {
        if (volume >= 1_000_000_000) {
            return String.format("%.2fB", volume / 1_000_000_000);
        } else if (volume >= 1_000_000) {
            return String.format("%.2fM", volume / 1_000_000);
        } else if (volume >= 1_000) {
            return String.format("%.0fk", volume / 1_000);
        } else {
            return String.format("%.0f", volume);
        }
    }

    /**
     * Helper to convert currency codes to symbols.
     */
    private String getCurrencySymbol(String currencyCode) {
        if (currencyCode == null) return "$"; // Default

        switch (currencyCode.toUpperCase()) {
            // --- NORTH & SOUTH AMERICA ---
            case "USD": return "$";      // US Dollar - United States
            case "CAD": return "C$";     // Canadian Dollar - Canada
            case "MXN": return "Mex$";   // Mexican Peso - Mexico
            case "BRL": return "R$";     // Brazilian Real - Brazil

            // --- EUROPE ---
            case "EUR": return "€";      // Euro - Eurozone (Germany, France, Italy, Spain, etc.)
            case "GBP": return "£";      // British Pound Sterling - United Kingdom
            case "CHF": return "CHF ";   // Swiss Franc - Switzerland
            case "SEK": return "kr ";    // Swedish Krona - Sweden
            case "NOK": return "kr ";    // Norwegian Krone - Norway
            case "DKK": return "kr ";    // Danish Krone - Denmark
            case "PLN": return "zł";     // Polish Zloty - Poland
            case "RUB": return "₽";      // Russian Ruble - Russia
            case "TRY": return "₺";      // Turkish Lira - Turkey

            // --- ASIA ---
            case "JPY": return "¥";      // Japanese Yen - Japan
            case "CNY": return "CN¥";    // Chinese Yuan / Renminbi - China
            case "HKD": return "HK$";    // Hong Kong Dollar - Hong Kong
            case "INR": return "₹";      // Indian Rupee - India
            case "KRW": return "₩";      // South Korean Won - South Korea
            case "TWD": return "NT$";    // New Taiwan Dollar - Taiwan
            case "SGD": return "S$";     // Singapore Dollar - Singapore
            case "IDR": return "Rp";     // Indonesian Rupiah - Indonesia
            case "THB": return "฿";      // Thai Baht - Thailand
            case "MYR": return "RM";     // Malaysian Ringgit - Malaysia

            // --- OCEANIA ---
            case "AUD": return "A$";     // Australian Dollar - Australia
            case "NZD": return "NZ$";    // New Zealand Dollar - New Zealand

            // --- MIDDLE EAST & AFRICA ---
            case "ILS": return "₪";      // Israeli New Shekel - Israel
            case "SAR": return "SAR ";   // Saudi Riyal - Saudi Arabia
            case "AED": return "AED ";   // UAE Dirham - United Arab Emirates
            case "ZAR": return "R";      // South African Rand - South Africa

            // --- DEFAULT ---
            default: return "?";         // Returns the "?" symbol by default for unknown currencies
        }
    }

    /**
     * Shows error message when API keys are missing or invalid.
     *
     * @param apiStatus error message describing the API key issue
     */
    private void showErrorApiKeyMessage(String apiStatus) {
        chart.setErrorMessage("API Key missing/configuration");
        lblPrice.setText("—");
        lblChange.setText("API error");
        lblChange.setBackground(new Color(255, 230, 230)); // Light Red
        lblChange.setForeground(new Color(180, 0, 0));     // Dark Red
        lblCompanyName.setText(currentSymbol);
        lblTicker.setText(currentSymbol);
        lblOpen.setText("Open: —");
        lblHigh.setText("High: —");
        lblVolume.setText("Volume: —");
        lblLastUpdate.setText("");

        // USING THE NOTIFICATION MANAGER
        NotificationManager.getInstance().showError("Missing API Key", apiStatus);
    }

    /**
     * Shows error message when stock data cannot be loaded.
     */
    private void showErrorData() {
        chart.setErrorMessage("No data available");
        lblPrice.setText("—");
        lblChange.setText("No quote");
        

        lblChange.setBackground(new Color(240, 240, 240)); 
        lblChange.setForeground(Color.GRAY);
        
        lblCompanyName.setText(currentSymbol);
        lblTicker.setText(currentSymbol);
        lblOpen.setText("Open: —");
        lblHigh.setText("High: —");
        lblVolume.setText("Volume: —");
        lblLastUpdate.setText("");
    }
}