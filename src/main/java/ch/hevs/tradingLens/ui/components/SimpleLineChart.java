package ch.hevs.tradingLens.ui.components;

import ch.hevs.tradingLens.models.CandleSeries;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.text.DecimalFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * Features:
 * </p>
 * <ul>
 *   <li>Responsive line chart with axes, value grid and formatted labels.</li>
 *   <li>Hover effect showing tooltip with accurate price and timestamp at the mouse location.</li>
 *   <li>Protects against division-by-zero errors on flat or empty input data sets.</li>
 *   <li>Properly handles real financial market timestamps (trading days only).</li>
 *   <li>Adapted for usage in TradingLens with support for various time periods.</li>
 *   <li>Displays times in Swiss timezone for user convenience.</li>
 * </ul>
 * AI has been used to code part of this code.
 */
public class SimpleLineChart extends JPanel {
    private CandleSeries data;
    private String period = "1Y"; //Period displayed by default upon opening
    private boolean loading = false;
    private String errorMessage = null;

    private Color lineColor = new Color(0, 122, 255);
    private Color gridColor = new Color(230, 230, 230);
    private Color tooltipColor = new Color(0, 0, 0, 180);
    private Color tooltipTextColor = Color.WHITE;
    private Color axisLabelColor = new Color(80, 80, 80);

    private int hoverIndex = -1;

    private final DecimalFormat priceFormat = new DecimalFormat("$#,##0.00");
    // Putting legend of axe X in english
    // Ajout de HH:mm pour afficher l'heure précise dans le tooltip
    private final DateTimeFormatter tooltipDateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm").withLocale(java.util.Locale.ENGLISH);
    private final DateTimeFormatter axisDateFormatter = DateTimeFormatter.ofPattern("MMM dd").withLocale(java.util.Locale.ENGLISH);

    // Swiss timezone for display
    private final ZoneId swissZone = ZoneId.of("Europe/Zurich");
    // We need the market zone to set the close time correctly (New York)
    private final ZoneId marketZone = ZoneId.of("America/New_York");

    /**
     * Constructs a new SimpleLineChart.
     * Sets a default preferred size and installs mouse listeners for hover tooltips.
     */
    public SimpleLineChart() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(500, 450));
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (data == null || data.isEmpty()) return;
                int closestIndex = findClosestDataPoint(e.getX());
                if (closestIndex != hoverIndex) {
                    hoverIndex = closestIndex;
                    repaint();
                }
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                hoverIndex = -1;
                repaint();
            }
        });
    }

    /**
     * Sets the chart's data and period label with real financial timestamps.
     * 
     * <p>
     * This method should be used when you have real timestamp data from financial APIs.
     * It ensures that the chart displays accurate trading day information.
     * </p>
     *
     * @param data CandleSeries containing real timestamps and price series from API
     * @param period Period token ("1D", "5D", "1M", "3M", "6M", "9M", "1Y")
     */
    public void setData(CandleSeries data, String period) {
        this.data = data;
        this.period = period;
        this.loading = false;
        this.errorMessage = null;
        
        // DEBUG: Log the real timestamps being used
        if (data != null && !data.isEmpty()) {
            List<Long> timestamps = data.getTimestamps();
            System.out.println("📊 SimpleLineChart: Using " + timestamps.size() + " real timestamps");
            if (!timestamps.isEmpty()) {
                LocalDateTime first = LocalDateTime.ofInstant(Instant.ofEpochSecond(timestamps.get(0)), ZoneId.systemDefault());
                LocalDateTime last = LocalDateTime.ofInstant(Instant.ofEpochSecond(timestamps.get(timestamps.size()-1)), ZoneId.systemDefault());
                System.out.println("📅 Date range: " + first.toLocalDate() + " to " + last.toLocalDate());
            }
        }
        
        repaint();
    }

    /**
     * Sets the loading state of the chart.
     * @param loading true if loading, false otherwise
     */
    public void setLoading(boolean loading) {
        this.loading = loading;
        if (loading) {
            this.errorMessage = null;
        }
        repaint();
    }

    /**
     * Sets an error message to display.
     * @param message Error message
     */
    public void setErrorMessage(String message) {
        this.errorMessage = message;
        this.loading = false;
        repaint();
    }

    /**
     * Finds the closest data point on the X axis to the given pixel coordinate.
     * Uses index-based calculation to handle gaps in market data (nights/weekends).
     *
     * @param x mouse coordinate
     * @return index of closest data point, or -1 if not found
     */
    private int findClosestDataPoint(int x) {
        if (data == null || data.isEmpty()) return -1;
        List<Long> timestamps = data.getTimestamps();
        int width = getWidth();
        
        // Margins defined in drawChart
        int paddingLeft = 30; 
        int paddingRight = 30;
        int chartWidth = width - paddingLeft - paddingRight;

        int count = timestamps.size();
        if (count <= 1) return 0;

        // Math: Calculate how many pixels represent one single data point
        // Example: If chart is 500px wide and we have 100 points, stepX = 5px.
        double stepX = (double) chartWidth / (count - 1);

        // Reverse calculation: Convert Mouse Pixel (X) back to Data Index
        // (MousePosition - Margin) / pixelsPerPoint = Index
        int index = (int) Math.round((x - paddingLeft) / stepX);

        // Clamp index to valid bounds (prevent crashing if mouse is outside the chart area)
        if (index < 0) index = 0;
        if (index >= count) index = count - 1;

        return index;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int width = getWidth();
        int height = getHeight();

        if (loading) {
            drawCenteredText(g2d, "Loading...", width, height);
            g2d.dispose();
            return;
        }
        if (errorMessage != null) {
            drawCenteredText(g2d, errorMessage, width, height);
            g2d.dispose();
            return;
        }
        if (data == null || data.isEmpty()) {
            drawCenteredText(g2d, "No data available", width, height);
            g2d.dispose();
            return;
        }

        drawChart(g2d, width, height);
        g2d.dispose();
    }

    /**
     * Draws a centered label message.
     */
    private void drawCenteredText(Graphics2D g2d, String text, int width, int height) {
        FontMetrics metrics = g2d.getFontMetrics();
        int x = (width - metrics.stringWidth(text)) / 2;
        int y = (height - metrics.getHeight()) / 2 + metrics.getAscent();
        g2d.setColor(Color.GRAY);
        g2d.drawString(text, x, y);
    }

    /**
     * Draws chart axes, grid, line, labels, and tooltip if present.
     */
    private void drawChart(Graphics2D g2d, int width, int height) {
        int paddingLeft = 30;
        int paddingRight = 30;
        int paddingTop = 30;
        int paddingBottom = 50;

        List<Long> timestamps = data.getTimestamps();
        List<Double> prices = data.getPrices();

        if (timestamps.size() != prices.size() || timestamps.isEmpty()) {
            drawCenteredText(g2d, "Invalid data format", width, height);
            return;
        }

        double minPrice = data.getMinPrice() * 0.99;
        double maxPrice = data.getMaxPrice() * 1.01;
        // Note: minTimestamp/maxTimestamp are NOT used anymore for X scaling
        // We use the list index instead.

        int chartWidth = width - paddingLeft - paddingRight;
        int chartHeight = height - paddingTop - paddingBottom;

        // Draw axes
        g2d.setColor(Color.DARK_GRAY);
        g2d.drawLine(paddingLeft, height - paddingBottom, width - paddingRight, height - paddingBottom);
        g2d.drawLine(paddingLeft, paddingTop, paddingLeft, height - paddingBottom);

        // Draw grid and labels
        drawGridLines(g2d, paddingLeft, paddingRight, paddingTop, paddingBottom, chartWidth, chartHeight,
                width, height, minPrice, maxPrice, timestamps);

        // Draw price line
        drawPriceLine(g2d, paddingLeft, paddingTop, paddingBottom, chartWidth, chartHeight,
                width, height, timestamps, prices, minPrice, maxPrice);

        // Draw hover tooltip
        if (hoverIndex >= 0 && hoverIndex < timestamps.size()) {
            drawHoverTooltip(g2d, paddingLeft, paddingTop, paddingBottom, chartWidth, chartHeight,
                    hoverIndex, timestamps, prices, minPrice, maxPrice);
        }

        // Draw axis labels (X and Y)
        drawAxisLabels(g2d, width, height, paddingLeft, paddingBottom);
    }

    /**
     * Draw axis labels for X (time) and Y (price).
     */
    private void drawAxisLabels(Graphics2D g2d, int width, int height, int paddingLeft, int paddingBottom) {
        g2d.setColor(axisLabelColor);
        Font originalFont = g2d.getFont();
        Font labelFont = new Font(originalFont.getName(), Font.BOLD, 12);
        g2d.setFont(labelFont);

        // --- Label TIME (Axe X) ---
        String xLabel = "Time";
        FontMetrics metrics = g2d.getFontMetrics();
        int xLabelWidth = metrics.stringWidth(xLabel);
        int xLabelX = width / 2 - xLabelWidth / 2;
        int xLabelY = 20;
        g2d.drawString(xLabel, xLabelX, xLabelY);

        // --- Label PRICE (Axe Y) ---
        String yLabel = "Price";
        AffineTransform originalTransform = g2d.getTransform();
        g2d.translate(width - 20, height / 2);
        g2d.rotate(-Math.PI * 1.50); // Rotation of -90 degrees
        int yLabelWidth = metrics.stringWidth(yLabel);
        g2d.drawString(yLabel, -yLabelWidth / 2, 0);
        g2d.setTransform(originalTransform);
        g2d.setFont(originalFont);
    }

    /**
     * Draws grid lines with labels for axes using index-based positioning.
     * This ensures grid lines align with actual data points and avoids "night gaps".
     *
     * @param g2d Graphics context
     * @param paddingLeft Left margin
     * @param paddingRight Right margin
     * @param paddingTop Top margin
     * @param paddingBottom Bottom margin
     * @param chartWidth Width of the drawing area
     * @param chartHeight Height of the drawing area
     * @param panelWidth Total panel width
     * @param panelHeight Total panel height
     * @param minPrice Minimum price for Y scaling
     * @param maxPrice Maximum price for Y scaling
     * @param timestamps List of timestamps (used for X labels)
     */
    private void drawGridLines(Graphics2D g2d, int paddingLeft, int paddingRight, int paddingTop, int paddingBottom,
                               int chartWidth, int chartHeight, int panelWidth, int panelHeight,
                               double minPrice, double maxPrice, List<Long> timestamps) {
        g2d.setColor(gridColor);

        // --- Y Axis Grid (Price) ---
        int numPriceLines = 5;
        double priceRange = maxPrice - minPrice;
        if (priceRange == 0) {
            priceRange = (maxPrice == 0) ? 1.0 : Math.abs(maxPrice * 0.05);
            minPrice -= priceRange / 2;
            maxPrice += priceRange / 2;
        }
        double priceStep = (maxPrice - minPrice) / numPriceLines;

        for (int i = 0; i <= numPriceLines; i++) {
            double price = minPrice + i * priceStep;
            int y = paddingTop + chartHeight - (int) (chartHeight * (price - minPrice) / (maxPrice - minPrice));
            g2d.drawLine(paddingLeft, y, panelWidth - paddingRight, y);

            String priceLabel = String.valueOf(Math.round(price));
            FontMetrics metrics = g2d.getFontMetrics();
            g2d.setColor(Color.DARK_GRAY);
            g2d.drawString(priceLabel, paddingLeft - metrics.stringWidth(priceLabel) - 5, y + 5);
            g2d.setColor(gridColor);
        }

        // --- X Axis Grid (Time) - Index Based ---
        int numTimeLines = 4;
        int count = timestamps.size();

        if (count > 1) {
            double stepX = (double) chartWidth / (count - 1);

            // Use fixed number of lines (loop 0 to 4) to GUARANTEE start and end points are drawn.
            // Previous logic (i += step) could miss the last point due to rounding errors.
            for (int i = 0; i <= numTimeLines; i++) {
                
                // Calculate the exact index proportionally: (i / total_lines) * total_points
                // This ensures we always hit index 0 (start) and index count-1 (end).
                int index = (int) ((long) i * (count - 1) / numTimeLines);

                // Safety check
                if (index >= count) index = count - 1;

                int x = paddingLeft + (int) (index * stepX);

                // Draw vertical line
                g2d.drawLine(x, paddingTop, x, panelHeight - paddingBottom);

                // Convert timestamp to Swiss time for display
                long timestamp = timestamps.get(index);
                LocalDateTime swissDateTime = LocalDateTime.ofInstant(Instant.ofEpochSecond(timestamp), swissZone);
                String timeLabel = formatDateTime(swissDateTime, period);

                FontMetrics metrics = g2d.getFontMetrics();
                g2d.setColor(Color.DARK_GRAY);

                // Center text on the line
                g2d.drawString(timeLabel, x - metrics.stringWidth(timeLabel) / 2, panelHeight - paddingBottom + 20);
                g2d.setColor(gridColor);
            }
        }
    }

    /**
     * Draws the main line and gradient fill using index-based X coordinates.
     *
     * @param g2d Graphics context
     * @param paddingLeft Left margin
     * @param paddingTop Top margin
     * @param paddingBottom Bottom margin
     * @param chartWidth Width of the drawing area
     * @param chartHeight Height of the drawing area
     * @param panelWidth Total panel width
     * @param panelHeight Total panel height
     * @param timestamps List of timestamps
     * @param prices List of prices
     * @param minPrice Min price for scaling
     * @param maxPrice Max price for scaling
     */
    private void drawPriceLine(Graphics2D g2d, int paddingLeft, int paddingTop, int paddingBottom,
                               int chartWidth, int chartHeight, int panelWidth, int panelHeight,
                               List<Long> timestamps, List<Double> prices,
                               double minPrice, double maxPrice) {
        Path2D pricePath = new Path2D.Double();
        boolean started = false;

        // X Scale is based on the number of points (Indices), not timestamp values
        int count = timestamps.size();
        double stepX = (count > 1) ? (double) chartWidth / (count - 1) : 0;

        // Scale Factor: How many pixels represent $1 of price change?
        // Example: Height 200px / ($150 max - $100 min) = 4 pixels per dollar.
        double yScale = (maxPrice != minPrice) ? chartHeight / (maxPrice - minPrice) : 1.0;

        for (int i = 0; i < count; i++) {
            // Calculate X pixel: Start at left margin + (index * pixels per point)
            double x = paddingLeft + (i * stepX);
            
            // Calculate Y pixel:
            // 1. (price - min) gives the value above the baseline.
            // 2. Multiply by yScale to get pixels.
            // 3. Subtract from (paddingTop + chartHeight) because in Java Graphics, Y=0 is the TOP, not the bottom.
            double y = paddingTop + chartHeight - (prices.get(i) - minPrice) * yScale;
            
            if (!started) {
                pricePath.moveTo(x, y);
                started = true;
            } else {
                pricePath.lineTo(x, y);
            }
        }
        g2d.setColor(lineColor);
        g2d.setStroke(new BasicStroke(2f));
        g2d.draw(pricePath);

        // Fill gradient area
        if (started) {
            double lastX = paddingLeft + ((count - 1) * stepX);
            double lastY = panelHeight - paddingBottom;
            pricePath.lineTo(lastX, lastY);
            pricePath.lineTo(paddingLeft, lastY);
            pricePath.closePath();

            Paint originalPaint = g2d.getPaint();
            GradientPaint gradient = new GradientPaint(
                    0, paddingTop, new Color(lineColor.getRed(), lineColor.getGreen(), lineColor.getBlue(), 80),
                    0, panelHeight - paddingBottom, new Color(lineColor.getRed(), lineColor.getGreen(), lineColor.getBlue(), 10)
            );
            g2d.setPaint(gradient);
            g2d.fill(pricePath);
            g2d.setPaint(originalPaint);
        }
    }

    /**
     * Draws an info tooltip at a data point on hover using index-based positioning.
     *
     * @param g2d Graphics context
     * @param paddingLeft Left margin
     * @param paddingTop Top margin
     * @param paddingBottom Bottom margin
     * @param chartWidth Width of the drawing area
     * @param chartHeight Height of the drawing area
     * @param index Index of the data point to highlight
     * @param timestamps List of timestamps
     * @param prices List of prices
     * @param minPrice Min price for scaling
     * @param maxPrice Max price for scaling
     */
    private void drawHoverTooltip(Graphics2D g2d, int paddingLeft, int paddingTop, int paddingBottom,
                                  int chartWidth, int chartHeight, int index, List<Long> timestamps, List<Double> prices,
                                  double minPrice, double maxPrice) {
        
        int count = timestamps.size();
        double stepX = (count > 1) ? (double) chartWidth / (count - 1) : 0;
        double yScale = (maxPrice != minPrice) ? chartHeight / (maxPrice - minPrice) : 1.0;

        double x = paddingLeft + (index * stepX);
        double y = paddingTop + chartHeight - (prices.get(index) - minPrice) * yScale;

        g2d.setColor(lineColor.darker());
        Ellipse2D point = new Ellipse2D.Double(x - 4, y - 4, 8, 8);
        g2d.fill(point);
        g2d.setColor(Color.WHITE);
        Ellipse2D innerPoint = new Ellipse2D.Double(x - 2, y - 2, 4, 4);
        g2d.fill(innerPoint);

        String priceText = priceFormat.format(prices.get(index));
// Handle End-of-Day timestamps vs Intraday timestamps
        LocalDateTime dateTime;
        long rawTimestamp = timestamps.get(index);

        // Check if we are in a "Daily" period (where bars represent full days)
        // 1D, 5D, 1M, 3M usually have intraday data (minute/hour resolution)
        // 6M, 9M, 1Y usually have daily resolution (1 point = 1 day)
        boolean isDailyPeriod = period.equals("6M") || period.equals("9M") || period.equals("1Y");

        if (isDailyPeriod) {
            // For Daily periods, the timestamp from Polygon is often start of day.
            // We want to display the Market Close time (16:00 NY time) converted to Swiss time.

            // 1. Get the date in the Market Timezone (NY)
            LocalDate dateInNy = Instant.ofEpochSecond(rawTimestamp).atZone(marketZone).toLocalDate();

            // 2. Create a LocalDateTime at 16:00 (Market Close) in NY
            LocalDateTime closeInNy = LocalDateTime.of(dateInNy, LocalTime.of(16, 0));

            // 3. Convert that specific moment to Swiss time for display
            dateTime = closeInNy.atZone(marketZone).withZoneSameInstant(swissZone).toLocalDateTime();
        } else {
            // For Intraday (1D, 5D, etc.)
            // The rawTimestamp is the START of the candle in UTC.
            // We need to convert this UTC timestamp to the Market Time (NY) first to ensure
            // we are looking at the right trading day, and then show it in Swiss time.

            // Note: Since rawTimestamp is Epoch Seconds, it is absolute (UTC).
            // Converting it directly to Swiss Zone is usually correct for "current moment",
            // but to align with market hours perceived by the user:

            dateTime = LocalDateTime.ofInstant(Instant.ofEpochSecond(rawTimestamp), swissZone);
        }

        String timeText = dateTime.format(tooltipDateFormatter);

        FontMetrics metrics = g2d.getFontMetrics();
        int textWidth = Math.max(metrics.stringWidth(priceText), metrics.stringWidth(timeText));
        int tooltipWidth = textWidth + 20;
        int tooltipHeight = 2 * metrics.getHeight() + 10;

        int tooltipX = (int) x + 10;
        if (tooltipX + tooltipWidth > getWidth()) {
            tooltipX = (int) x - tooltipWidth - 10;
        }
        int tooltipY = (int) y - tooltipHeight - 10;
        if (tooltipY < 0) {
            tooltipY = (int) y + 10;
        }

        g2d.setColor(tooltipColor);
        g2d.fillRoundRect(tooltipX, tooltipY, tooltipWidth, tooltipHeight, 8, 8);

        g2d.setColor(tooltipTextColor);
        g2d.drawString(priceText, tooltipX + 10, tooltipY + metrics.getAscent() + 5);
        g2d.drawString(timeText, tooltipX + 10, tooltipY + tooltipHeight - metrics.getDescent() - 5);
    }

    /**
     * Updates the session times for "1D" period.
     * @param sessionStart market opening timestamp
     * @param sessionEnd market closing timestamp
     */
    public void setSessionBounds(long sessionStart, long sessionEnd) {
        // This method is kept for compatibility but not used in the new implementation
        // as we handle session bounds directly in the data processing
    }

    /**
     * Formats the date and time based on the specified period.
     *
     * @param dateTime The LocalDateTime object to format.
     * @param period The period string (e.g., "1D", "1M", "1Y").
     * @return A formatted date and time string.
     */
    private String formatDateTime(LocalDateTime dateTime, String period) {
        DateTimeFormatter formatter;
        // Enforce English locale to avoid system language (e.g. French "août" -> "Aug")
        java.util.Locale locale = java.util.Locale.ENGLISH;

        switch (period) {
            case "1D":
                formatter = DateTimeFormatter.ofPattern("HH:mm").withLocale(locale);
                break;
            case "5D":
                formatter = DateTimeFormatter.ofPattern("MMM dd").withLocale(locale);
                break;
            case "1M":
            case "3M":
                formatter = DateTimeFormatter.ofPattern("MMM dd");
            case "6M":
                // Use "MMM dd" (e.g. "Jan 12") for these periods to be concise and precise
                formatter = DateTimeFormatter.ofPattern("MMM dd").withLocale(locale);
                break;
            default:
                // For longer periods (9M, 1Y), "MMM yyyy" (e.g. "Jan 2025") is standard
                formatter = DateTimeFormatter.ofPattern("MMM yyyy").withLocale(locale);
                break;
        }

        return dateTime.format(formatter);
    }
}