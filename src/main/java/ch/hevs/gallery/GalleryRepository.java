package ch.hevs.gallery;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Handles all disk operations for the Gallery application (images and albums file).
 * AI has been used to code part of this code.
 */
public class GalleryRepository {

    /**
     * Ensures the Gallery directories exist.
     *
     * @throws IOException if the directories cannot be created
     */
    public void ensureDirectories() throws IOException {
        Files.createDirectories(GalleryPaths.getGalleryDir());
        Files.createDirectories(GalleryPaths.getImagesDir());
    }

    /**
     * Lists all images stored in the Gallery image directory.
     *
     * @return a sorted list of image paths
     */
    public List<Path> listImages() {
        List<Path> result = new ArrayList<>();

        try {
            ensureDirectories();
            Path folder = GalleryPaths.getImagesDir();

            try (Stream<Path> stream = Files.list(folder)) {
                stream
                        .filter(p -> !Files.isDirectory(p))
                        .filter(GalleryRepository::isSupportedImage)
                        .sorted(Comparator.comparing(p -> p.getFileName().toString().toLowerCase()))
                        .forEach(result::add);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return result;
    }

    /**
     * Reads an image from disk.
     *
     * @param imagePath the image path
     * @return the loaded image, or {@code null} if it cannot be read
     */
    public BufferedImage readImage(Path imagePath) {
        Objects.requireNonNull(imagePath, "imagePath");
        try {
            return ImageIO.read(imagePath.toFile());
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Saves a filtered copy into the Gallery images directory.
     *
     * <p>
     * Copies are always saved as PNG files to guarantee that an ImageIO writer exists.
     * </p>
     *
     * @param imageToSave the image content
     * @param originalFileName the original file name (used to build a base name)
     * @param suffix suffix added to the base name (e.g. "_bw", "_sepia")
     * @return the target path that was written
     * @throws IOException if the file cannot be written
     */
    public Path saveCopyAsPng(BufferedImage imageToSave, String originalFileName, String suffix) throws IOException {
        Objects.requireNonNull(imageToSave, "imageToSave");
        Objects.requireNonNull(originalFileName, "originalFileName");

        ensureDirectories();

        String baseName = stripExtension(originalFileName);
        String effectiveSuffix = (suffix != null && !suffix.isBlank()) ? suffix : "_copy";

        String targetBase = baseName + effectiveSuffix;
        Path folder = GalleryPaths.getImagesDir();

        Path target = folder.resolve(targetBase + ".png");
        int counter = 1;
        while (Files.exists(target)) {
            target = folder.resolve(targetBase + "_" + counter + ".png");
            counter++;
        }

        boolean ok = ImageIO.write(imageToSave, "png", target.toFile());
        if (!ok) {
            throw new IOException("No ImageIO writer found for PNG format.");
        }

        return target;
    }

    /**
     * Returns the albums file path.
     */
    public Path getAlbumsFile() {
        return GalleryPaths.getAlbumsFile();
    }

    private static boolean isSupportedImage(Path p) {
        String name = p.getFileName().toString().toLowerCase();
        return name.endsWith(".jpg") || name.endsWith(".jpeg")
                || name.endsWith(".png") || name.endsWith(".gif");
    }

    private static String stripExtension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return (dot > 0) ? fileName.substring(0, dot) : fileName;
    }
}
