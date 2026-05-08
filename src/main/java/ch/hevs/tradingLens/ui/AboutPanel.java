package ch.hevs.tradingLens.ui;

import ch.hevs.tradingLens.TradingLensPanel;

import javax.swing.*;
import java.awt.*;

/**
 * Panel displaying information about the TradingLens application.
 * Contains version info and credits.
 * AI has been used to code part of this code.
 */
public class AboutPanel extends JPanel {

    /**
     * Constructs the AboutPanel.
     *
     * @param parent The parent TradingLensPanel for navigation
     */
    public AboutPanel(TradingLensPanel parent) {
        setLayout(new BorderLayout());

        add(new JLabel(
                        "<html><center>TradingLens<br>Version 1.0<br>By Eliot</center></html>",
                        SwingConstants.CENTER),
                BorderLayout.CENTER
        );

        JButton back = new JButton("Back");
        back.addActionListener(e -> parent.navigate("HOME"));
        add(back, BorderLayout.SOUTH);
    }
}
