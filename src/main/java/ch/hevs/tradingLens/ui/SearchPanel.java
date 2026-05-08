package ch.hevs.tradingLens.ui;

import ch.hevs.tradingLens.TradingLensPanel;
import ch.hevs.tradingLens.local_storage.CacheManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * Panel providing stock search functionality.
 * Allows users to search for stocks by symbol or name and view suggestions.
 * AI has been used to code part of this code.
 */
public class SearchPanel extends JPanel {

    private final TradingLensPanel parent;
    private final JTextField searchField;
    private final JPanel resultsPanel;
    private final JPanel suggestionsPanel;

    // Sample data (in real app, this would come from API)
    private final Map<String, String> stockData = new LinkedHashMap<>();
    private final List<String> popularStocks = Arrays.asList("AAPL", "GOOGL", "MSFT", "NVDA", "TSLA");

    /**
     * Constructs a new SearchPanel.
     *
     * @param parent The main TradingLens panel for navigation
     */
    public SearchPanel(TradingLensPanel parent) {
        this.parent = parent;

        // Initialize stock data
        stockData.put("GOOGL", "Alphabet Inc. · NASDAQ");
        stockData.put("GOOG", "Alphabet Inc. · NASDAQ");
        stockData.put("AAPL", "Apple Inc. · NASDAQ");
        stockData.put("MSFT", "Microsoft Corporation · NASDAQ");
        stockData.put("NVDA", "NVIDIA Corporation · NASDAQ");
        stockData.put("TSLA", "Tesla, Inc. · NASDAQ");
        stockData.put("AMZN", "Amazon.com Inc. · NASDAQ");

        setLayout(new BorderLayout(0, 0));
        setBackground(new Color(245, 245, 247));

        // HEADER WITH SEARCH BAR
        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(12, 16, 12, 16));

        JButton backButton = new JButton("←");
        backButton.setFont(new Font("SansSerif", Font.BOLD, 18));
        backButton.setFocusPainted(false);
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.addActionListener(e -> parent.navigate("HOME"));
        header.add(backButton, BorderLayout.WEST);

        JLabel searchLabel = new JLabel("Search");
        searchLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        header.add(searchLabel, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);

        // MAIN CONTENT
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(new Color(245, 245, 247));
        mainContent.setBorder(new EmptyBorder(12, 16, 12, 16));

        // SEARCH FIELD
        JPanel searchContainer = new JPanel(new BorderLayout(8, 0));
        searchContainer.setBackground(Color.WHITE);
        searchContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                new EmptyBorder(10, 12, 10, 12)
        ));
        searchContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JLabel searchIcon = new JLabel("🔍");
        searchContainer.add(searchIcon, BorderLayout.WEST);

        searchField = new JTextField();
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        searchField.setBorder(null);
        searchField.addActionListener(e -> performSearch(searchField.getText().trim()));
        searchField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) {
                performSearch(searchField.getText().trim());
            }
        });
        searchContainer.add(searchField, BorderLayout.CENTER);

        JButton clearButton = new JButton("✕");
        clearButton.setFocusPainted(false);
        clearButton.setBorderPainted(false);
        clearButton.setContentAreaFilled(false);
        clearButton.setFont(new Font("SansSerif", Font.PLAIN, 18));
        clearButton.addActionListener(e -> {
            searchField.setText("");
            clearResults();
        });
        searchContainer.add(clearButton, BorderLayout.EAST);

        mainContent.add(searchContainer);
        mainContent.add(Box.createVerticalStrut(16));

        // SEARCH RESULTS SECTION
        JLabel resultsLabel = new JLabel("Search Results");
        resultsLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        resultsLabel.setForeground(Color.GRAY);
        resultsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainContent.add(resultsLabel);
        mainContent.add(Box.createVerticalStrut(8));

        resultsPanel = new JPanel();
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
        resultsPanel.setBackground(new Color(245, 245, 247));
        resultsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainContent.add(resultsPanel);

        mainContent.add(Box.createVerticalStrut(24));

        // POPULAR STOCKS SECTION
        JLabel popularLabel = new JLabel("Popular Stocks");
        popularLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        popularLabel.setForeground(Color.GRAY);
        popularLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainContent.add(popularLabel);
        mainContent.add(Box.createVerticalStrut(8));

        JPanel popularPanel = new JPanel();
        popularPanel.setLayout(new BoxLayout(popularPanel, BoxLayout.Y_AXIS));
        popularPanel.setBackground(new Color(245, 245, 247));
        popularPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        for (String symbol : popularStocks) {
            popularPanel.add(createStockItem(symbol, stockData.get(symbol), false));
            popularPanel.add(Box.createVerticalStrut(4));
        }

        mainContent.add(popularPanel);
        mainContent.add(Box.createVerticalStrut(24));

        // SUGGESTIONS SECTION
        suggestionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        suggestionsPanel.setBackground(new Color(245, 245, 247));
        suggestionsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainContent.add(suggestionsPanel);

        // BOTTOM BUTTONS
        mainContent.add(Box.createVerticalGlue());

        JButton goButton = new JButton("Go");
        goButton.setBackground(new Color(0, 122, 255));
        goButton.setForeground(Color.WHITE);
        goButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        goButton.setFocusPainted(false);
        goButton.setBorderPainted(false);
        goButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        goButton.addActionListener(e -> {
            String query = searchField.getText().trim().toUpperCase();
            if (!query.isEmpty()) {
                parent.showStockDetail(query);
            }
        });
        mainContent.add(goButton);

        JScrollPane scrollPane = new JScrollPane(mainContent);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createStockItem(String symbol, String description, boolean showPrice) {
        JPanel item = new JPanel(new BorderLayout(12, 4));
        item.setBackground(Color.WHITE);
        item.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                new EmptyBorder(12, 16, 12, 16)
        ));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);

        JLabel symbolLabel = new JLabel(symbol);
        symbolLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        symbolLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel descLabel = new JLabel(description);
        descLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        descLabel.setForeground(Color.GRAY);
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        leftPanel.add(symbolLabel);
        leftPanel.add(Box.createVerticalStrut(4));
        leftPanel.add(descLabel);

        item.add(leftPanel, BorderLayout.CENTER);

        if (showPrice) {
            JPanel rightPanel = new JPanel();
            rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
            rightPanel.setOpaque(false);

            JLabel priceLabel = new JLabel("$281.19");
            priceLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
            priceLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

            JLabel changeLabel = new JLabel("+8.18%");
            changeLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
            changeLabel.setForeground(new Color(0, 180, 60));
            changeLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

            rightPanel.add(priceLabel);
            rightPanel.add(Box.createVerticalStrut(4));
            rightPanel.add(changeLabel);

            item.add(rightPanel, BorderLayout.EAST);
        }

        item.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                parent.showStockDetail(symbol);
            }

            public void mouseEntered(java.awt.event.MouseEvent e) {
                item.setBackground(new Color(240, 240, 242));
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                item.setBackground(Color.WHITE);
            }
        });

        return item;
    }

    private void performSearch(String query) {
        resultsPanel.removeAll();
        suggestionsPanel.removeAll();

        if (query.isEmpty()) {
            resultsPanel.revalidate();
            resultsPanel.repaint();
            return;
        }

        String upperQuery = query.toUpperCase();
        List<String> matches = new ArrayList<>();

        for (Map.Entry<String, String> entry : stockData.entrySet()) {
            if (entry.getKey().contains(upperQuery) ||
                    entry.getValue().toUpperCase().contains(upperQuery)) {
                matches.add(entry.getKey());
            }
        }

        if (matches.isEmpty()) {
            JLabel noResults = new JLabel("No results found");
            noResults.setForeground(Color.GRAY);
            resultsPanel.add(noResults);
        } else {
            for (String symbol : matches) {
                resultsPanel.add(createStockItem(symbol, stockData.get(symbol), true));
                resultsPanel.add(Box.createVerticalStrut(4));
            }

            // Add suggestions
            for (String symbol : matches) {
                JButton suggestionButton = new JButton(symbol);
                suggestionButton.setFont(new Font("SansSerif", Font.PLAIN, 14));
                suggestionButton.setBackground(Color.WHITE);
                suggestionButton.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                        new EmptyBorder(8, 16, 8, 16)
                ));
                suggestionButton.setFocusPainted(false);
                suggestionButton.addActionListener(e -> {
                    searchField.setText(symbol);
                    performSearch(symbol);
                });
                suggestionsPanel.add(suggestionButton);
            }
        }

        resultsPanel.revalidate();
        resultsPanel.repaint();
        suggestionsPanel.revalidate();
        suggestionsPanel.repaint();
    }

    private void clearResults() {
        resultsPanel.removeAll();
        suggestionsPanel.removeAll();
        resultsPanel.revalidate();
        resultsPanel.repaint();
        suggestionsPanel.revalidate();
        suggestionsPanel.repaint();
    }
}