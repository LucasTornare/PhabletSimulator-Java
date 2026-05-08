package ch.hevs.phablet.util;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public final class AppIcons {

    private AppIcons() {}

    public static ImageIcon loadAppLogo(String fileName) {
        URL url = AppIcons.class.getResource("/Logos/" + fileName);

        if (url == null) {
            System.err.println("Logo not found: " + fileName);
            return null;
        }

        return new ImageIcon(url);
    }

    public static ImageIcon loadAppLogoScaled(String fileName, int size) {
        ImageIcon icon = loadAppLogo(fileName);
        if (icon == null) {
            return null;
        }

        Image scaled = icon.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }
}
