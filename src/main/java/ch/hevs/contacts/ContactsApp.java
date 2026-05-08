package ch.hevs.contacts;

import javax.swing.*;
import java.awt.*;

/**
 * The main application controller for the Contacts application.
 * Manages the main frame and initialization of the contacts panel.
 */
public class ContactsApp {
    private JFrame frame;
    private ContactsPanel contactsPanel;

    /**
     * Launches the Contacts application in a standalone frame.
     * If a frame already exists, it is made visible; otherwise, a new frame is
     * created.
     */
    public void launch() {
        SwingUtilities.invokeLater(this::launchInFrame);
    }

    /**
     * Creates or shows the application frame with the contacts panel.
     * If the frame already exists, it is made visible.
     * Otherwise, creates a new JFrame with default size and settings.
     */
    private void launchInFrame() {
        if (frame != null) {
            frame.setVisible(true);
            return;
        }

        frame = new JFrame("Contacts");
        contactsPanel = new ContactsPanel();
        frame.setContentPane(contactsPanel);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setPreferredSize(new Dimension(800, 600));
        frame.pack();
        frame.setLocationRelativeTo(null); // Center the window
        frame.setVisible(true);
    }

    // Method to get the panel directly for embedding
    /**
     * Retrieves the {@link ContactsPanel} instance, creating it if necessary.
     * Use this method when embedding the contacts view into another container.
     *
     * @return The contacts panel instance.
     */
    public ContactsPanel getContactsPanel() {
        if (contactsPanel == null) {
            contactsPanel = new ContactsPanel();
        }
        return contactsPanel;
    }
}
