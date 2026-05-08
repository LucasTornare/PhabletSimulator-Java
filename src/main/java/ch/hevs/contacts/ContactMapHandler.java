package ch.hevs.contacts;

import com.google.gson.JsonObject;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Handles contact location map operations including display, geocoding, and
 * caching.
 * This class encapsulates all map-related functionality for the Contacts
 * application.
 */
public class ContactMapHandler {
    private final GoogleMapClient googleMapClient;
    private JPanel mapPanel;
    private JLabel mapLabel;
    private final JLabel mapFullLabel;
    private final CardLayout cardLayout;
    private final JPanel cards;

    /**
     * Creates a new ContactMapHandler.
     *
     * @param googleMapClient The Google Maps client for geocoding and map
     *                        retrieval.
     * @param mapFullLabel    The label for displaying full-screen maps.
     * @param cardLayout      The card layout for switching views.
     * @param cards           The cards panel containing different views.
     */
    public ContactMapHandler(GoogleMapClient googleMapClient, JLabel mapFullLabel,
            CardLayout cardLayout, JPanel cards) {
        this.googleMapClient = googleMapClient;
        this.mapFullLabel = mapFullLabel;
        this.cardLayout = cardLayout;
        this.cards = cards;
    }

    /**
     * Creates the map section panel to display address location on a map.
     *
     * @return The map section panel.
     */
    public JPanel createMapSection() {
        mapPanel = new JPanel(new BorderLayout(5, 5));
        mapPanel.setBorder(new EmptyBorder(10, 0, 10, 0));

        JLabel titleLabel = new JLabel("Location Map");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD));
        mapPanel.add(titleLabel, BorderLayout.NORTH);

        // Create the map label with placeholder text
        mapLabel = new JLabel("No address - Enter an address to see the map");
        mapLabel.setHorizontalAlignment(SwingConstants.CENTER);
        mapLabel.setVerticalAlignment(SwingConstants.CENTER);
        mapLabel.setPreferredSize(new Dimension(ContactsConstants.MAP_DISPLAY_WIDTH,
                ContactsConstants.MAP_DISPLAY_HEIGHT));
        mapLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        JPanel mapWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        mapWrapper.add(mapLabel);
        mapPanel.add(mapWrapper, BorderLayout.CENTER);

        return mapPanel;
    }

    /**
     * Updates the map display based on the contact's address.
     *
     * @param contact The contact whose address to map.
     */
    public void updateMap(Contact contact) {
        if (mapLabel == null)
            return;

        // Clear the current map
        mapLabel.setIcon(null);

        // Check if API key is configured
        if (!googleMapClient.hasApiKey()) {
            mapLabel.setText("Please add the google map API key to get the maps");
            return;
        }

        mapLabel.setText("Loading map...");

        // Check if contact has addresses
        List<LabeledValue> addresses = contact.getAddresses();
        if (addresses == null || addresses.isEmpty()) {
            mapLabel.setText("No address - Enter an address to see the map");
            return;
        }

        String firstAddress = addresses.get(0).getValue();
        if (firstAddress == null || firstAddress.trim().isEmpty()) {
            mapLabel.setText("No address - Enter an address to see the map");
            return;
        }

        // CHECK CACHE FIRST: If we have a stored cache path and the file exists, load
        // it directly to avoid costly API calls.
        String cachePath = contact.getMapCachePath();
        if (cachePath != null && ContactsStorage.mapCacheExists(cachePath)) {
            new Thread(() -> {
                googleMapClient.getMapImageFromPath(cachePath).thenAccept(imageIcon -> {
                    SwingUtilities.invokeLater(() -> {
                        if (imageIcon != null) {
                            setScaledMapImage(mapLabel, imageIcon);
                        } else {
                            // Fallback if loading failed
                            mapLabel.setText("Map available but failed to load");
                        }
                    });
                });
            }).start();
            return;
        }

        // NO CACHE: Geocode the address and display the map (this will also cache the
        // result for next time)
        new Thread(() -> {
            JsonObject geoResult = googleMapClient.geocodeAddress(firstAddress);
            if (geoResult != null && geoResult.has("lat") && geoResult.has("lon")) {
                double lat = geoResult.get("lat").getAsDouble();
                double lon = geoResult.get("lon").getAsDouble();

                googleMapClient.getMapImage(lat, lon).thenAccept(imageIcon -> {
                    SwingUtilities.invokeLater(() -> {
                        if (imageIcon != null) {
                            setScaledMapImage(mapLabel, imageIcon);
                        } else {
                            mapLabel.setText("Map not available");
                        }
                    });
                });
            } else {
                SwingUtilities.invokeLater(() -> {
                    mapLabel.setText("Could not geocode address");
                });
            }
        }).start();
    }

    /**
     * Sets a scaled map image on the label and configures click behavior.
     *
     * @param label     The label to update.
     * @param imageIcon The original full-size image.
     */
    private void setScaledMapImage(JLabel label, ImageIcon imageIcon) {
        Image scaledImage = imageIcon.getImage().getScaledInstance(
                ContactsConstants.MAP_DISPLAY_WIDTH,
                ContactsConstants.MAP_DISPLAY_HEIGHT,
                Image.SCALE_SMOOTH);
        label.setIcon(new ImageIcon(scaledImage));
        label.setText("");
        label.setToolTipText("Click to enlarge map");
        addMapClickListener(label, imageIcon);
    }

    /**
     * Adds a click listener to the map label to show a larger version.
     *
     * @param label     The label to attach the listener to.
     * @param fullImage The full-size image to show on click.
     */
    private void addMapClickListener(JLabel label, ImageIcon fullImage) {
        // Remove existing listeners first
        for (java.awt.event.MouseListener ml : label.getMouseListeners()) {
            label.removeMouseListener(ml);
        }

        label.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 1 && label.getIcon() != null) {
                    mapFullLabel.setIcon(fullImage);
                    cardLayout.show(cards, "MAP_FULL");
                }
            }
        });
    }

    /**
     * Clears the map display.
     */
    public void clearMap() {
        if (mapLabel != null) {
            mapLabel.setIcon(null);
            mapLabel.setText("No address - Enter an address to see the map");
            // Remove any click listeners
            for (java.awt.event.MouseListener ml : mapLabel.getMouseListeners()) {
                mapLabel.removeMouseListener(ml);
            }
        }
    }

    /**
     * Generates a map cache path for the given address by geocoding it.
     *
     * @param address The address string.
     * @return The map cache path, or {@code null} if geocoding fails.
     */
    public String generateMapCachePath(String address) {
        if (address == null || address.trim().isEmpty()) {
            return null;
        }

        // Geocode the address to get coordinates
        JsonObject geoResult = googleMapClient.geocodeAddress(address);
        if (geoResult != null && geoResult.has("lat") && geoResult.has("lon")) {
            double lat = geoResult.get("lat").getAsDouble();
            double lon = geoResult.get("lon").getAsDouble();

            // Generate and return the map cache path
            return ContactsStorage.generateMapCachePath(lat, lon);
        }
        return null;
    }
}
