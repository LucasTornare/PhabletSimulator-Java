package ch.hevs.tradingLens.ui;

import ch.hevs.tradingLens.TradingLensPanel;
import ch.hevs.tradingLens.facade.MarketDataFacade;
import ch.hevs.tradingLens.ui.components.SimpleLineChart;
import ch.hevs.tradingLens.models.CandleSeries;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Chart panel for TradingLens application.
 *
 * <p>
 * Displays only the historical trend chart using facade; no
 * direct cache or API access. Handles missing API keys.
 * </p>
 * AI has been used to code part of this code.
 */
public class ChartPanel extends JPanel {

    private final SimpleLineChart chart;
    private final JLabel lblLastUpdate;
    private String currentSymbol = "GOOGL";
    private String currentPeriod = "1Y";

    /**
     * Constructs the ChartPanel.
     *
     * @param parent Parent TradingLensPanel for navigation.
     */
    public ChartPanel(TradingLensPanel parent) {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        JLabel title = new JLabel("Trend", SwingConstants.LEFT);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        add(title, BorderLayout.NORTH);

        chart = new SimpleLineChart();
        add(chart, BorderLayout.CENTER);

        lblLastUpdate = new JLabel("Last update: —", SwingConstants.RIGHT);
        lblLastUpdate.setFont(new Font("SansSerif", Font.ITALIC, 10));
        add(lblLastUpdate, BorderLayout.SOUTH);

        JButton back = new JButton("Back");
        back.addActionListener(e -> parent.navigate("HOME"));
        add(back, BorderLayout.WEST);

    }

    /**
     * Loads the chart for the given symbol and period.
     */
    public void loadChart(String symbol, String period) {
        this.currentSymbol = symbol;
        this.currentPeriod = period;

        // Comment out the blocking verification block.
        // Let MarketDataFacade attempt to load the data. The FinnhubService and PolygonService services will display “Key Missing” popups themselves if necessary.
        /*String apiStatus = MarketDataFacade.getApiKeysStatus();
        if (apiStatus != null) {
            chart.setErrorMessage("API key(s) missing");
            lblLastUpdate.setText("");
            JOptionPane.showMessageDialog(this, apiStatus, "TradingLens Setup", JOptionPane.ERROR_MESSAGE);
            return;
        }

         */

        chart.setLoading(true);
        lblLastUpdate.setText("");

        new Thread(() -> {
            Map<String, Object> data = MarketDataFacade.loadStockData(symbol, period);
            if (data == null) {
                SwingUtilities.invokeLater(() -> {
                    chart.setErrorMessage("No data");
                    lblLastUpdate.setText("");
                });
                return;
            }
            SwingUtilities.invokeLater(() -> {
                List<Double> chartValues = (List<Double>) data.get("chartSeries");
                Object chartTimesObj = data.get("chartTimes"); // RECUPERER LES TEMPS

                if (chartValues != null && !chartValues.isEmpty() && chartTimesObj != null) {
                    // Robust conversion of timestamps (as in HomePanel)
                    List<Long> chartTimes = new ArrayList<>();
                    if (chartTimesObj instanceof List) {
                        List<?> rawTimes = (List<?>) chartTimesObj;
                        for (Object time : rawTimes) {
                            if (time instanceof Double) chartTimes.add(((Double) time).longValue());
                            else if (time instanceof Long) chartTimes.add((Long) time);
                            else if (time instanceof Number) chartTimes.add(((Number) time).longValue());
                        }
                    }

                    // Using setData with actual dates (real data)
                    if (!chartTimes.isEmpty() && chartTimes.size() == chartValues.size()) {
                        // Pass null for volumes as we don't display them in this simple chart
                        CandleSeries candleSeries = new CandleSeries(chartTimes, chartValues, null);
                        chart.setData(candleSeries, period);
                    } else {
                        chart.setErrorMessage("No chart data.");
                    }
                } else {
                    chart.setErrorMessage("No chart data.");
                }

                String lastTs = (String)data.get("lastUpdated");
                if (lastTs != null && !lastTs.isEmpty()) {
                    lblLastUpdate.setText("Last update: " + lastTs.replace("T", " ").replace("Z", ""));
                } else {
                    lblLastUpdate.setText("");
                }
            });
        }).start();
    }
}