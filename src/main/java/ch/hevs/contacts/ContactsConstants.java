package ch.hevs.contacts;

/**
 * Central repository for all constants used in the Contacts application.
 * This class prevents magic numbers and hardcoded strings scattered throughout
 * the codebase.
 */
public final class ContactsConstants {

    private ContactsConstants() {
        // Prevent instantiation
    }

    // ==================== UI Dimensions ====================

    /**
     * Size (width and height) of the circular contact profile image in pixels.
     */
    public static final int CONTACT_IMAGE_SIZE = 100;

    /**
     * Width of the map display thumbnail in the contact editor.
     */
    public static final int MAP_DISPLAY_WIDTH = 300;

    /**
     * Height of the map display thumbnail in the contact editor.
     */
    public static final int MAP_DISPLAY_HEIGHT = 200;

    // ==================== Form Labels ====================

    /**
     * Available label options for phones, emails, and addresses.
     */
    public static final String[] CONTACT_LABELS = { "Personal", "Work", "Other" };

    /**
     * Default label for new phone/email/address entries.
     */
    public static final String DEFAULT_LABEL = "Personal";

    // ==================== Map Configuration ====================

    /**
     * Google Maps zoom level for static map images.
     */
    public static final int MAP_ZOOM_LEVEL = 15;

    /**
     * Size in pixels for map images fetched from Google Static Maps API.
     */
    public static final int MAP_IMAGE_SIZE_PX = 400;
}
