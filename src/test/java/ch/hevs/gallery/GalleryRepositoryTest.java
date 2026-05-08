package ch.hevs.gallery;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GalleryRepositoryTest {

    private String previousUserHome;
    private Path tempHome;

    @BeforeEach
    void setUp() throws IOException {
        previousUserHome = System.getProperty("user.home");
        tempHome = Files.createTempDirectory("gallery-repo-test-home");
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
    void testSaveCopyCreatesUniqueNames() throws IOException {
        GalleryRepository repo = new GalleryRepository();
        repo.ensureDirectories();

        BufferedImage img = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
        Path p1 = repo.saveCopyAsPng(img, "photo.jpg", "_bw");
        Path p2 = repo.saveCopyAsPng(img, "photo.jpg", "_bw");

        assertTrue(Files.exists(p1));
        assertTrue(Files.exists(p2));
        assertNotEquals(p1.getFileName().toString(), p2.getFileName().toString());
        assertTrue(p2.getFileName().toString().contains("_1"));

        List<Path> images = repo.listImages();
        assertEquals(2, images.size());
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
