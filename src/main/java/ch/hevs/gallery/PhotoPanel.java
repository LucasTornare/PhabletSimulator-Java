package ch.hevs.gallery;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Panel used in the photo and filters views.
 * It draws the whole image while preserving the aspect ratio (aspect-fit).
 * AI has been used to code part of this code.
 */
public class PhotoPanel extends JPanel {

    private BufferedImage image;

    /**
     * Sets the image to display and repaints the panel.
     *
     * @param image the image to display
     */
    public void setImage(BufferedImage image) {
        this.image = image;
        repaint();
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

        float scale = Math.min((float) pw / iw, (float) ph / ih);
        int w = (int) (iw * scale);
        int h = (int) (ih * scale);
        int x = (pw - w) / 2;
        int y = (ph - h) / 2;

        g.drawImage(image, x, y, w, h, null);
    }
}
