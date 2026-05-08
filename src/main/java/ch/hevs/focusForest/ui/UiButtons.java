package ch.hevs.focusForest.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Utility class used to create consistently styled buttons across the UI.
 *
 * <p>
 * This class centralizes all button styling logic so that UI pages only focus
 * on layout and behavior, not visual appearance.
 * </p>
 *
 * <p>
 * All methods are static and the constructor is private, making this
 * a pure utility class.
 * </p>
 */
public final class UiButtons {

    private UiButtons() {
        // Utility class: no instances allowed
    }

    /**
     * Creates a flat icon-only button.
     *
     * <p>
     * The button size is forced to match the icon size exactly,
     * making it suitable for toolbar buttons or icon actions.
     * </p>
     *
     * @param icon the icon to display on the button
     * @return a styled JButton
     */
    public static JButton create(Icon icon) {
        JButton b = new JButton(icon);
        styleFlatButton(b);

        // Icon-only sizing to have same size for the button and icon
        if (icon != null) {
            Dimension d = new Dimension(icon.getIconWidth(), icon.getIconHeight());
            b.setPreferredSize(d);
            b.setMinimumSize(d);
            b.setMaximumSize(d);
        }

        return b;
    }

    /**
     * Creates a navigation button with text displayed under the icon.
     *
     * <p>
     * Unlike {@link #create(Icon)}, this method does not force the button size.
     * This allows layout managers such as {@link GridLayout} to control
     * the final dimensions and keep all navigation buttons aligned.
     * </p>
     *
     * @param text the button text
     * @param icon the button icon
     * @return a styled navigation JButton
     */
    public static JButton createNav(String text, Icon icon) {
        JButton b = new JButton(text, icon);
        styleFlatButton(b);

        // Text under icon
        b.setHorizontalTextPosition(SwingConstants.CENTER);
        b.setVerticalTextPosition(SwingConstants.BOTTOM);

        // Do not force size: let the layout manager handle it
        b.setPreferredSize(null);
        b.setMinimumSize(null);
        b.setMaximumSize(null);

        return b;
    }

    /**
     * Applies a flat, icon-focused style to a button.
     *
     * <p>
     * This removes borders, background painting, focus indicators,
     * and margins to create a clean, modern look.
     * </p>
     *
     * <p>
     * Centralizing this logic avoids duplicated styling code
     * and guarantees visual consistency across the application.
     * </p>
     */
    private static void styleFlatButton(AbstractButton b) {
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setOpaque(false);

        b.setMargin(new Insets(0, 0, 0, 0));
        b.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
}
