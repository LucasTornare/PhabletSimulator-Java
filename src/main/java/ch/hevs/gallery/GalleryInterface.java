package ch.hevs.gallery;

import ch.hevs.phablet.os.ApplicationInterface;

/**
 * Phablet application entry point for the Gallery.
 *
 * <p>Defines the metadata displayed by the phablet simulator (name, author, version and icon).</p>
 * AI has been used to code part of this code.
 */
public class GalleryInterface extends ApplicationInterface {
    /**
     * Creates the Gallery application interface and initializes its metadata.
     */
    public GalleryInterface() {
        super.name = "Gallery";
        super.Author = "Sonny Contat";
        super.version = 1;

        super.logoFile = "gallery.png";
    }

}
