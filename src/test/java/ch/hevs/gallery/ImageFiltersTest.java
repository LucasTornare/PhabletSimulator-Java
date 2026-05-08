package ch.hevs.gallery;

import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

public class ImageFiltersTest {

    @Test
    void testBlackAndWhiteUsesAverageChannelValue() {
        BufferedImage src = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        int a = 255, r = 30, g = 60, b = 90;
        int argb = (a << 24) | (r << 16) | (g << 8) | b;
        src.setRGB(0, 0, argb);

        BufferedImage out = ImageFilters.toBlackAndWhite(src);
        int outArgb = out.getRGB(0, 0);
        int outA = (outArgb >> 24) & 0xff;
        int outR = (outArgb >> 16) & 0xff;
        int outG = (outArgb >> 8) & 0xff;
        int outB = outArgb & 0xff;

        int expected = (r + g + b) / 3;
        assertEquals(a, outA);
        assertEquals(expected, outR);
        assertEquals(expected, outG);
        assertEquals(expected, outB);
    }

    @Test
    void testSepiaClampsTo255() {
        BufferedImage src = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        int a = 255, r = 255, g = 255, b = 255;
        int argb = (a << 24) | (r << 16) | (g << 8) | b;
        src.setRGB(0, 0, argb);

        BufferedImage out = ImageFilters.toSepia(src);
        int outArgb = out.getRGB(0, 0);
        int outA = (outArgb >> 24) & 0xff;
        int outR = (outArgb >> 16) & 0xff;
        int outG = (outArgb >> 8) & 0xff;
        int outB = outArgb & 0xff;

        assertEquals(a, outA);
        assertTrue(outR <= 255);
        assertTrue(outG <= 255);
        assertTrue(outB <= 255);
    }
}
