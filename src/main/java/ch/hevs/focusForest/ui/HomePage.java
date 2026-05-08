package ch.hevs.focusForest.ui;

import ch.hevs.focusForest.service.EncouragementService;
import ch.hevs.focusForest.service.FocusStats;
import ch.hevs.focusForest.model.Forest;
import ch.hevs.focusForest.util.FFIcons;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * HomePage is the main dashboard of the FocusForest application.
 *
 * <p>
 * It displays:
 * </p>
 * <ul>
 *   <li>global statistics (trees grown, focus minutes)</li>
 *   <li>a "Focus Streak" block with an encouragement message</li>
 *   <li>a start button to begin a focus session</li>
 * </ul>
 *
 * <p>
 * This page avoids regenerating the encouragement message on every navigation:
 * the message is generated once at creation time, then refreshed only when a
 * focus session finishes (meaningful event).
 * </p>
 */

public class HomePage extends JPanel {

    private FocusPage focusPage;
    private List<Forest> forests;

    private JLabel treesLabel;
    private JLabel focusLabel;
    private JLabel countTreesLabel;
    private JLabel countFocusLabel;

    // We reuse this label to display a dynamic encouragement message
    // (either local fallback, or later an API-generated message).
    private JLabel subtitleStreak;

    // Service that generates the encouragement message.
    private final EncouragementService encouragementService = new EncouragementService();

    // Cache: we store the last message so we do NOT regenerate/re-call the API
    // every time the user navigates back to HomePage.
    private String lastEncouragement;

    /**
     * Creates the HomePage panel and initializes all UI components.
     *
     * <p>
     * The constructor also generates an initial encouragement message once,
     * because CardLayout typically reuses the same panel instance when navigating.
     * </p>
     *
     * @param layout the CardLayout used to navigate between screens
     * @param mainPanel the parent panel containing all pages (CardLayout container)
     * @param focusPage the focus session page used to start a session
     * @param forests shared list of forests used to compute statistics
     */
    public HomePage(CardLayout layout, JPanel mainPanel, FocusPage focusPage, List<Forest> forests) {
        this.focusPage = focusPage;
        this.forests = forests;

        // Layout general
        setLayout(new BorderLayout(20, 20));
        setBackground(Color.white);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Panel for title & subtitle
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titlePanel.setOpaque(false);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titleLabel = new JLabel();
        titleLabel.setText("Welcome back");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitleLabel = new JLabel();
        subtitleLabel.setText("Ready to grow your Forest ?");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 15));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);
        add(titlePanel, BorderLayout.NORTH);

        // Center zone
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);
        add(center, BorderLayout.CENTER);

        // Statistic panel row
        JPanel statsRow = new JPanel(new GridLayout(1, 2, 12, 0));
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        statsRow.setOpaque(false);
        statsRow.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        center.add(statsRow);

        // Trees panel
        JPanel treePanel = new JPanel();
        treePanel.setLayout(new BoxLayout(treePanel, BoxLayout.Y_AXIS));
        treePanel.setBackground(new Color(220, 245, 220));
        treePanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        treePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        treePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

        countTreesLabel = new JLabel("-");
        countTreesLabel.setFont(new Font("Arial", Font.BOLD, 16));
        countTreesLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        treesLabel = new JLabel("Trees Grown");
        treesLabel.setFont(new Font("Arial", Font.BOLD, 16));
        treesLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        treePanel.add(Box.createVerticalGlue());
        treePanel.add(countTreesLabel);
        treePanel.add(Box.createVerticalStrut(6));
        treePanel.add(treesLabel);
        treePanel.add(Box.createVerticalGlue());
        statsRow.add(treePanel);

        // Focus time panel
        JPanel timeFocusPanel = new JPanel();
        timeFocusPanel.setLayout(new BoxLayout(timeFocusPanel, BoxLayout.Y_AXIS));
        timeFocusPanel.setBackground(new Color(255, 245, 210));
        timeFocusPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        timeFocusPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        timeFocusPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

        countFocusLabel = new JLabel("-");
        countFocusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        countFocusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        focusLabel = new JLabel("Focus Minutes");
        focusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        focusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        timeFocusPanel.add(Box.createVerticalGlue());
        timeFocusPanel.add(countFocusLabel);
        timeFocusPanel.add(Box.createVerticalStrut(6));
        timeFocusPanel.add(focusLabel);
        timeFocusPanel.add(Box.createVerticalGlue());
        statsRow.add(timeFocusPanel);

        center.add(Box.createVerticalStrut(12));

        // Focus streak block
        JPanel focusStreak = new JPanel();
        focusStreak.setLayout(new BoxLayout(focusStreak, BoxLayout.Y_AXIS));
        focusStreak.setAlignmentX(Component.CENTER_ALIGNMENT);
        focusStreak.setOpaque(false);
        focusStreak.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        focusStreak.setMaximumSize(new Dimension(Integer.MAX_VALUE, 350));

        ImageIcon scaledIcon = FFIcons.loadScaled("tree.png", 120, 120);

        JLabel logo = new JLabel(scaledIcon);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleStreak = new JLabel("Focus Streak");
        titleStreak.setFont(new Font("Arial", Font.BOLD, 18));
        titleStreak.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Focus streak - subtitle (this label will show the encouragement message)
        subtitleStreak = new JLabel();
        subtitleStreak.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitleStreak.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitleStreak.setHorizontalAlignment(SwingConstants.CENTER);

        // Generate a first message once, when HomePage is created.
        // IMPORTANT: CardLayout usually creates HomePage only once, then reuses it.
        // So we do NOT call the API every time the user navigates to this page.
        lastEncouragement = encouragementService.generate(FocusStats.compute(forests));

        // Display it with HTML wrapping so long sentences fit the screen.
        setWrappedText(subtitleStreak, lastEncouragement, 260);

        center.add(Box.createVerticalGlue());
        focusStreak.add(logo);
        focusStreak.add(Box.createVerticalStrut(10));
        focusStreak.add(titleStreak);
        focusStreak.add(Box.createVerticalStrut(10));
        focusStreak.add(subtitleStreak);
        center.add(focusStreak);

        center.add(Box.createVerticalGlue());

        // Start button area
        JButton startButton = new JButton("Start Focus Session");
        startButton.setFont(new Font("Arial", Font.BOLD, 16));
        startButton.setForeground(Color.WHITE);
        startButton.setBackground(new Color(120, 200, 120));
        startButton.setOpaque(true);
        startButton.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        startButton.setFocusPainted(false);
        startButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        startButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        startButton.addActionListener(e -> {

            if (forests.isEmpty()) {
                JOptionPane.showMessageDialog(null, "You have no forest yet !");
                return;
            }

            String chosenForest = focusPage.selectForest();
            if (chosenForest == null) {
                return;
            }

            // Iterates forests; starts session when name matches
            for (int i = 0; i < forests.size(); i++) {
                if (forests.get(i).getName().equals(chosenForest)) {
                    layout.show(mainPanel, "focus");
                    focusPage.startSession(forests.get(i));
                    return;
                }
            }
        });

        center.add(startButton);

        refreshStats();
    }

    /**
     * Refreshes the encouragement message after a focus session ends.
     *
     * <p>
     * The encouragement generation may call an external API, so it runs in a background
     * thread to avoid freezing the Swing UI. UI updates are then applied on the EDT
     * using {@link SwingUtilities#invokeLater(Runnable)}.
     * </p>
     */
    public void requestEncouragementUpdate() {
        // Run the API call in a background thread so the UI does not freeze.
        new Thread(new Runnable() {
            @Override
            public void run() {
                FocusStats stats = FocusStats.compute(forests);
                // This may call the API (or fallback if API fails).
                final String msg = encouragementService.generate(stats);

                // Swing UI updates must happen on the Event Dispatch Thread (EDT).
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        lastEncouragement = msg;                          // cache the latest message
                        setWrappedText(subtitleStreak, msg, 260);// update UI with wrapping
                    }
                });
            }
        }).start();
    }

    /**
     * Refreshes the encouragement message after a focus session ends.
     *
     * <p>
     * The encouragement generation may call an external API, so it runs in a background
     * thread to avoid freezing the Swing UI. UI updates are then applied on the Event Dispatch Thread (EDT)
     * using {@link SwingUtilities#invokeLater(Runnable)}.
     * </p>
     */
    public void refreshStats() {
        FocusStats stats = FocusStats.compute(forests);

        int totalTrees = stats.getTotalTrees();
        int totalFocus = stats.getTotalFocusMinutes();

        countTreesLabel.setText(String.valueOf(totalTrees));
        countFocusLabel.setText(String.valueOf(totalFocus));

        if (totalTrees == 1) {
            treesLabel.setText("Tree Grown");
        } else {
            treesLabel.setText("Trees Grown");
        }

        if (totalFocus == 1) {
            focusLabel.setText("Focus Minute");
        } else {
            focusLabel.setText("Focus Minutes");
        }


    }

    /**
     * Displays a long text inside a JLabel with line breaks (word wrap).
     *
     * Swing JLabel does NOT wrap text automatically.
     * But JLabel supports a small subset of HTML.
     *
     * We use:
     * - <html> ... </html> to enable HTML rendering in JLabel
     * - a <div> with a fixed width to force line wrapping
     * - text-align:center to keep it centered
     */
    private void setWrappedText(JLabel label, String text, int widthPx) {
        if (text == null) {
            text = "";
        }

        // Escape special characters so the HTML is not broken
        // Example: if the API returns "<" or "&", HTML would interpret it as tags.
        String safe = escapeHtml(text);
        /*this text is not greater than the number of pixels specified @param "widthPx"
        Swing force the line breaking
         */
        label.setText("<html><div style='width:" + widthPx + "px; text-align:center;'>" + safe + "</div></html>");
    }

    /**
     * Minimal HTML escaping.
     * This prevents special characters from breaking the HTML rendering.
     * We transform & < > " into version that are valid in HTML and not interpreted as tags.</>
     */
    private String escapeHtml(String s) {
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

}
