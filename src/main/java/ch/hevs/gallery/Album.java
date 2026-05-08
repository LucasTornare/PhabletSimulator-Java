package ch.hevs.gallery;

import java.util.ArrayList;
import java.util.List;
/**
 * Represents an album within the Gallery application.
 */
public class Album {

    private String name;
    /**
     * File names of the photos that belong to this album.
     * Only the file name is stored (not the full path).
     */
    private List<String> photos;

    public Album() {
        // Empty constructor
    }

    /**
     * Creates a new album with the given name.
     *
     * @param name album name
     */
    public Album(String name) {
        this.name = name;
        this.photos = new ArrayList<>();
    }

    /**
     * Returns the album name.
     *
     * @return the album name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the list of photo file names contained in this album.
     *
     * @return the photo file names (mutable list)
     */
    public List<String> getPhotos() {
        if (photos == null) {
            photos = new ArrayList<>();
        }
        return photos;
    }

    /**
     * Adds a photo to this album if it is not already present.
     *
     * @param fileName the photo file name (without directory)
     */
    public void addPhoto(String fileName) {
        if (!getPhotos().contains(fileName)) {
            photos.add(fileName);
        }
    }
}
