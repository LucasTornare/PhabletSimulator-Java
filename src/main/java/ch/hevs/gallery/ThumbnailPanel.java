package ch.hevs.gallery;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Displays a thumbnail using an aspect-fill strategy (the image fills the panel).
 * AI has been used to code part of this code.
 */
public class ThumbnailPanel extends JPanel {

    private final BufferedImage image;

    /**
     * Creates a new thumbnail panel.
     *
     * @param image the image to display
     */
    public ThumbnailPanel(BufferedImage image) {
        this.image = image;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (image == null) return;

        int pw = getWidth();
        int ph = getHeight();
        int iw = image.getWidth();
        int ih = image.getHeight();

        if (pw <= 0 || ph <= 0) return;

        float scale = Math.max((float) pw / iw, (float) ph / ih);
        int w = (int) (iw * scale);
        int h = (int) (ih * scale);
        int x = (pw - w) / 2;
        int y = (ph - h) / 2;

        g.drawImage(image, x, y, w, h, null);
    }
}
