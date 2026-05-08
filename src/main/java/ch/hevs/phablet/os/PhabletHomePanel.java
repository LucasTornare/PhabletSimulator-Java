package ch.hevs.phablet.os;

import ch.hevs.contacts.*;
import ch.hevs.focusForest.launcher.FocusForestLauncher;
import ch.hevs.focusForest.ui.AppInterfaceFocusForest;
import ch.hevs.gallery.*;
import ch.hevs.phablet.util.AppIcons;
import ch.hevs.tradingLens.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class PhabletHomePanel extends JPanel {

    public PhabletHomePanel() {
        // Make this panel itself host the buttons in a 2x2 grid
        setLayout(new GridLayout(2, 2, 10, 10));
        // Add some padding around the buttons
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // App interface for each app
        AppInterfaceFocusForest ff = new AppInterfaceFocusForest();
        TradingLensInterface tl = new TradingLensInterface();
        GalleryInterface gi = new GalleryInterface();
        ContactAppInterface contacts = new ContactAppInterface();

        // Create the 4 buttons with specified labels and add them directly to this
        // panel
        JButton contactsButton = createAppButton(contacts.name, contacts.logoFile);
        JButton galleryButton = createAppButton(gi.name, gi.logoFile);
        JButton focusForestButton = createAppButton(ff.name, ff.logoFile);
        JButton tradingLensButton = createAppButton(tl.name, tl.logoFile);

        add(contactsButton);
        add(galleryButton);
        add(focusForestButton);
        add(tradingLensButton);

        contactsButton.addActionListener(e -> {
            // Create the contact panel
            ContactsApp contactApp = new ContactsApp();
            ContactsPanel contactsPanel = contactApp.getContactsPanel();

            showAppPanel(contactsPanel);

        });

        galleryButton.addActionListener(e -> {
            GalleryHomePage galleryPanel = new GalleryHomePage();
            showAppPanel(galleryPanel);
        });

        focusForestButton.addActionListener(e -> {
            // Create the focusForestPanel panel
            JPanel focusForestPanel = FocusForestLauncher.createFocusForestPanel();
            showAppPanel(focusForestPanel);

        });

        tradingLensButton.addActionListener(e -> {
            // Create the TradingLens panel
            TradingLensPanel tradingLensPanel = new TradingLensPanel();
            showAppPanel(tradingLensPanel);
        });
    }

    void showAppPanel(JPanel appPanel) {

        Container parentContainer = getParent();

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(appPanel, BorderLayout.CENTER);

        JButton backButton = new JButton("Back to Home");
        wrapper.add(backButton, BorderLayout.SOUTH);

        if (parentContainer != null) {
            parentContainer.remove(this);
            parentContainer.add(wrapper);
            parentContainer.revalidate();
            parentContainer.repaint();
        }

        // Bouton retour
        backButton.addActionListener(e -> {
            parentContainer.remove(wrapper);
            parentContainer.add(PhabletHomePanel.this);
            parentContainer.revalidate();
            parentContainer.repaint();

        });
    }

    private JButton createAppButton(String text, String logoFile) {
        int logoSize = 128; // taille standard pour le launcher
        ImageIcon icon = AppIcons.loadAppLogoScaled(logoFile, logoSize);

        JButton b = new JButton(text, icon);

        b.setFont(new Font("Arial", Font.BOLD, 16));

        // Icon on top, text below
        b.setHorizontalTextPosition(SwingConstants.CENTER);
        b.setVerticalTextPosition(SwingConstants.BOTTOM);

        // flat style
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return b;
    }

}
