package ch.hevs.gallery;

import ch.hevs.phablet.util.PhabletPaths;

import java.nio.file.Path;

/**
 * Centralizes all filesystem locations used by the Gallery application.
 *
 * <p>
 * The Gallery stores its persistent data under the shared Phablet directory:
 * </p>
 *
 * <pre>
 * {user.home}/phablet/data/ch/hevs/gallery
 * </pre>
 *
 * <p>
 * Images are stored in the {@code images} subdirectory, while albums are stored
 * in a JSON file located next to it.
 * </p>
 * AI has been used to code part of this code.
 */
public final class GalleryPaths {

    private static final String APP_DIR_NAME = "gallery";
    private static final String IMAGES_DIR_NAME = "images";
    private static final String ALBUMS_FILE_NAME = "albums.json";

    private GalleryPaths() {
        // Utility class
    }

    /**
     * Returns the Gallery base directory: {@code {user.home}/phablet/data/ch/hevs/gallery}.
     *
     * @return the Gallery base directory
     */
    public static Path getGalleryDir() {
        return PhabletPaths.getHevsDataDir().resolve(APP_DIR_NAME);
    }

    /**
     * Returns the directory containing all stored images.
     *
     * @return the images directory
     */
    public static Path getImagesDir() {
        return getGalleryDir().resolve(IMAGES_DIR_NAME);
    }

    /**
     * Returns the path to the albums JSON file.
     *
     * @return the albums JSON file path
     */
    public static Path getAlbumsFile() {
        return getGalleryDir().resolve(ALBUMS_FILE_NAME);
    }
}
