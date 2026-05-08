package ch.hevs.gallery;

import java.awt.image.BufferedImage;

/**
 * Image processing utilities for the Gallery application.
 * AI has been used to code part of this code.
 */
public final class ImageFilters {

    private ImageFilters() {
        // Utility class
    }

    /**
     * Converts the provided image to black and white (grayscale).
     *
     * @param src the source image
     * @return a new image instance containing the filtered result
     */
    public static BufferedImage toBlackAndWhite(BufferedImage src) {
        BufferedImage dest = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >> 24) & 0xff;
                int r = (argb >> 16) & 0xff;
                int g = (argb >> 8) & 0xff;
                int b = argb & 0xff;
                int gray = (r + g + b) / 3;
                int newArgb = (a << 24) | (gray << 16) | (gray << 8) | gray;
                dest.setRGB(x, y, newArgb);
            }
        }
        return dest;
    }

    /**
     * Applies a sepia tone effect to the provided image.
     *
     * @param src the source image
     * @return a new image instance containing the filtered result
     */
    public static BufferedImage toSepia(BufferedImage src) {
        BufferedImage dest = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >> 24) & 0xff;
                int r = (argb >> 16) & 0xff;
                int g = (argb >> 8) & 0xff;
                int b = argb & 0xff;

                int tr = (int) (0.393 * r + 0.769 * g + 0.189 * b);
                int tg = (int) (0.349 * r + 0.686 * g + 0.168 * b);
                int tb = (int) (0.272 * r + 0.534 * g + 0.131 * b);

                if (tr > 255) tr = 255;
                if (tg > 255) tg = 255;
                if (tb > 255) tb = 255;

                int newArgb = (a << 24) | (tr << 16) | (tg << 8) | tb;
                dest.setRGB(x, y, newArgb);
            }
        }
        return dest;
    }
}
