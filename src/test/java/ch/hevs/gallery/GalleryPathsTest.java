package ch.hevs.gallery;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class GalleryPathsTest {

    private String previousUserHome;
    private Path tempHome;

    @BeforeEach
    void setUp() throws IOException {
        previousUserHome = System.getProperty("user.home");
        tempHome = Files.createTempDirectory("gallery-test-home");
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
    void testPathsAreUnderPhabletDirectory() {
        Path base = GalleryPaths.getGalleryDir();
        assertTrue(base.toString().contains("phablet"));
        assertEquals(base.resolve("images"), GalleryPaths.getImagesDir());
        assertEquals(base.resolve("albums.json"), GalleryPaths.getAlbumsFile());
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
