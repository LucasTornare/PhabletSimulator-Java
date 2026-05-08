package ch.hevs.phablet.os;

import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class PhabletOSBase extends JPanel {

    private JPanel panelStatusBar = new JPanel();
    private JLabel labelTime = new JLabel();
    private JLabel labelBattery = new JLabel();

    public PhabletOSBase() {
        super();
        this.setLayout(new BorderLayout());
        panelStatusBar.setLayout(new BoxLayout(panelStatusBar, BoxLayout.X_AXIS));
        panelStatusBar.setBackground(Color.LIGHT_GRAY); // Pour visualiser le panel
        panelStatusBar.setPreferredSize(new Dimension(0, 30));
        
        // Set up time label on the left
        labelTime.setText(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        panelStatusBar.add(labelTime);
        
        // Add horizontal glue to push battery label to the right
        panelStatusBar.add(Box.createHorizontalGlue());
        
        // Set up battery label on the right
        labelBattery.setText("100% ");
        panelStatusBar.add(labelBattery);
        
        this.add(panelStatusBar, BorderLayout.NORTH);
        
        // Add the Home panel (app launcher) below the status bar
        JPanel homePanel = new PhabletHomePanel();
        this.add(homePanel, BorderLayout.CENTER);
        
        Timer clockTimer = new Timer(1000, e -> updateClock());
        clockTimer.start();
    }
    private void updateClock() {
        labelTime.setText(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }
}
