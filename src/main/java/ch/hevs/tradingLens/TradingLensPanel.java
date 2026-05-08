package ch.hevs.tradingLens;

import ch.hevs.tradingLens.ui.HomePanel;
import ch.hevs.tradingLens.ui.SearchPanel;
import ch.hevs.tradingLens.ui.ChartPanel;
import ch.hevs.tradingLens.ui.AboutPanel;
import ch.hevs.tradingLens.ui.NotificationManager;
import ch.hevs.tradingLens.local_storage.ConfigManager;

import javax.swing.*;
import java.awt.*;

/**
 * Main panel for the TradingLens application.
 *
 * <p>
 * This panel is the primary container for all TradingLens UI flows (using CardLayout).
 * </p>
 * <ul>
 *   <li>HOME - Main dashboard with stock details and prices</li>
 *   <li>SEARCH - Stock symbol search functionality</li>
 *   <li>CHART - Historical price charts</li>
 *   <li>ABOUT - App/about info</li>
 * </ul>
 * AI has been used to code part of this code.
 */
public class TradingLensPanel extends JPanel {

    private final CardLayout layout = new CardLayout();
    private final HomePanel homePanel;
    private final SearchPanel searchPanel;
    private final ChartPanel chartPanel;
    private final AboutPanel aboutPanel;

    /**
     * Creates and initializes the TradingLensPanel and all sub-panels.
     * Also ensures the config.properties file includes all required template entries
     * for API configuration on first launch.
     */
    public TradingLensPanel() {
        // Ensure config.properties template is created if needed
        ConfigManager.ensureFullConfigTemplate();

        // Save this panel as the parent for all future popups
        NotificationManager.getInstance().setParentComponent(this);

        setLayout(layout);

        homePanel = new HomePanel(this);
        searchPanel = new SearchPanel(this);
        chartPanel = new ChartPanel(this);
        aboutPanel = new AboutPanel(this);

        add(homePanel, "HOME");
        add(searchPanel, "SEARCH");
        add(chartPanel, "CHART");
        add(aboutPanel, "ABOUT");

        layout.show(this, "HOME");
    }

    /**
     * Navigates to a sub-panel by logical name.
     * @param page logical page name ("HOME", "SEARCH", "CHART", "ABOUT")
     */
    public void navigate(String page) {
        layout.show(this, page);
    }

    /**
     * Go to HOME and load a specific stock symbol.
     * Typically invoked from the search panel when a stock is selected.
     * @param symbol Stock symbol, e.g. "AAPL"
     */
    public void showStockDetail(String symbol) {
        // MODIFICATION: Call the overload that preserves the current period
        homePanel.loadStock(symbol); // Period selected displayed, not default period (1Y)
        layout.show(this, "HOME");
    }
}