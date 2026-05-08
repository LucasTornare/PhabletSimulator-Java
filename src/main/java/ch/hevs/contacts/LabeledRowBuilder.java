package ch.hevs.contacts;

import javax.swing.*;
import java.awt.*;

/**
 * Factory class for creating labeled row components used in dynamic contact
 * forms.
 * Eliminates code duplication by providing a single point for row creation.
 */
public class LabeledRowBuilder {

    /**
     * Creates a labeled row with a combo box, text field, and remove button.
     * The row is automatically added to the parent container.
     *
     * @param container    The parent panel to add the row to.
     * @param defaultLabel The default label to select in the combo box.
     * @param value        The initial value for the text field (null or empty for
     *                     blank).
     * @return The created row panel.
     */
    public static JPanel createRow(JPanel container, String defaultLabel, String value) {
        JPanel row = new JPanel(new BorderLayout(5, 5));

        JComboBox<String> combo = new JComboBox<>(ContactsConstants.CONTACT_LABELS);
        combo.setSelectedItem(defaultLabel != null ? defaultLabel : ContactsConstants.DEFAULT_LABEL);

        JTextField tf = new JTextField(value != null ? value : "");

        JButton remove = new JButton("-");
        remove.addActionListener(e -> {
            container.remove(row);
            container.revalidate();
            container.repaint();
        });

        row.add(combo, BorderLayout.WEST);
        row.add(tf, BorderLayout.CENTER);
        row.add(remove, BorderLayout.EAST);

        // Store references for later retrieval
        row.putClientProperty("combo", combo);
        row.putClientProperty("field", tf);

        container.add(row);
        return row;
    }

    /**
     * Creates a labeled row with default label and empty value.
     *
     * @param container    The parent panel to add the row to.
     * @param defaultLabel The default label to select in the combo box.
     * @return The created row panel.
     */
    public static JPanel createRow(JPanel container, String defaultLabel) {
        return createRow(container, defaultLabel, null);
    }
}
