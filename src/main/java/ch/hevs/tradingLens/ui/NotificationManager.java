package ch.hevs.tradingLens.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Centralized manager for application popups.
 * Ensures all dialogs are centered relative to the main Phablet panel and undecorated.
 * AI has been used to code part of this code.
 */
public class NotificationManager {

    private static NotificationManager instance;
    private Component parentComponent;

    // Flag to track if a popup has been displayed recently
    private boolean popupShown = false;

    private NotificationManager() { }

    public static NotificationManager getInstance() {
        if (instance == null) {
            instance = new NotificationManager();
        }
        return instance;
    }

    /**
     * Registers the main application panel as the parent for all popups.
     * @param parent The main JPanel of the application
     */
    public void setParentComponent(Component parent) {
        this.parentComponent = parent;
    }

    /**
     * Resets the popup tracking state. Call this before starting a data load.
     */
    public void resetPopupState() {
        this.popupShown = false;
    }

    /**
     * Checks if a popup has already been shown since the last reset.
     * @return true if a popup was shown
     */
    public boolean wasPopupShown() {
        return popupShown;
    }

    /**
     * Internal helper to create and show a fixed, undecorated dialog.
     * This prevents the user from dragging the popup outside the phablet screen.
     */
    private void showFixedDialog(String title, String message, int messageType) {
        // Mark that a popup occurred
        this.popupShown = true;

        SwingUtilities.invokeLater(() -> {
            // 1. Create content manually
            JOptionPane optionPane = new JOptionPane(message, messageType);
            optionPane.setOptionType(JOptionPane.DEFAULT_OPTION); // OK button only

            // 2. Create a JDialog attached to the parent window
            Window parentWindow = SwingUtilities.getWindowAncestor(parentComponent);
            JDialog dialog = new JDialog(parentWindow, title, Dialog.ModalityType.APPLICATION_MODAL);

            // 3. VITAL: Remove decorations (Title bar) so it cannot be dragged
            dialog.setUndecorated(true);

            // 4. Add content and a border (since we removed the system border)
            dialog.setContentPane(optionPane);
            ((JComponent) dialog.getContentPane()).setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));

            // 5. Handle button clicks to close the dialog
            optionPane.addPropertyChangeListener(e -> {
                if (JOptionPane.VALUE_PROPERTY.equals(e.getPropertyName())
                        && e.getNewValue() != JOptionPane.UNINITIALIZED_VALUE) {
                    dialog.dispose();
                }
            });

            // 6. Pack and Center relative to the Phablet
            dialog.pack();
            if (parentComponent != null) {
                dialog.setLocationRelativeTo(parentComponent);
            }
            dialog.setVisible(true);
        });
    }

    /**
     * Shows an error popup centered on the application.
     */
    public void showError(String title, String message) {
        showFixedDialog(title, message, JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Shows a warning popup centered on the application.
     */
    public void showWarning(String title, String message) {
        showFixedDialog(title, message, JOptionPane.WARNING_MESSAGE);
    }
}