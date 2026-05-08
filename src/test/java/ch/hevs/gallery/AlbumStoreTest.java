package ch.hevs.gallery;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class AlbumStoreTest {

    private String previousUserHome;
    private Path tempHome;

    @BeforeEach
    void setUp() throws IOException {
        previousUserHome = System.getProperty("user.home");
        tempHome = Files.createTempDirectory("album-store-test-home");
        System.setProperty("user.home", tempHome.toString());
    }

    @AfterEach
    void tearDown() throws IOException {
        if (previousUserHome != null) {
            System.setProperty("user.home", previousUserHome);
        }
        deleteRecursively(tempHome);
    }

    @Test
    void testCreateAddRemoveAndReload() {
        Path albumsFile = GalleryPaths.getAlbumsFile();
        AlbumStore store = new AlbumStore(albumsFile);

        store.createAlbum("Holidays");
        store.addPhotoToAlbum("Holidays", "img1.jpg");
        store.addPhotoToAlbum("Holidays", "img2.png");

        Album album = store.getAlbumByName("Holidays");
        assertNotNull(album);
        assertEquals(2, album.getPhotos().size());

        store.removePhotoFromAlbum("Holidays", "img1.jpg");
        assertEquals(1, store.getAlbumByName("Holidays").getPhotos().size());

        // Reload from disk and verify persistence
        AlbumStore reloaded = new AlbumStore(albumsFile);
        Album reloadedAlbum = reloaded.getAlbumByName("Holidays");
        assertNotNull(reloadedAlbum);
        assertEquals(1, reloadedAlbum.getPhotos().size());
        assertEquals("img2.png", reloadedAlbum.getPhotos().get(0));
    }

    private static void deleteRecursively(Path path) throws IOException {
        if (path == null || !Files.exists(path)) return;
        Files.walk(path)
                .sorted((a, b) -> b.getNameCount() - a.getNameCount())
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {
                    }
                });
    }
}
