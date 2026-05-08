package ch.hevs.focusForest.ui.components;

import ch.hevs.focusForest.model.Forest;
import ch.hevs.focusForest.ui.ForestPage;

import javax.swing.*;
import java.awt.*;

/**
 * ForestCardPanel is a UI component representing a single forest.
 *
 * <p>
 * It displays the forest name along with its main statistics:
 * number of planted trees and total focus time.
 * </p>
 *
 * <p>
 * This panel is used inside {@link ForestPage} to provide
 * a compact and readable overview of each forest.
 * </p>
 */
public class ForestCardPanel extends JPanel{

    private Forest forest;
    private JLabel treesLabel;
    private JLabel timeLabel;

    /**
     * Creates a card panel for a given forest.
     *
     * <p>
     * The panel initializes its layout and displays the
     * forest name, planted trees count, and total focus time.
     * </p>
     *
     * @param forest the forest whose information is displayed
     */
    public ForestCardPanel(Forest forest){
        this.forest = forest;

        setLayout(new BorderLayout());
        setBackground(forest.getColor());
        setBorder(BorderFactory.createEmptyBorder(16,16,16,16));
        setPreferredSize(new Dimension(0, 80));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        //title label
        JLabel titleLabel = new JLabel();
        titleLabel.setText(forest.getName());
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));

        //info Panel containing trees planted and time focus
        JPanel infoPanel = new JPanel(new GridLayout(1,2,12,0));
        infoPanel.setOpaque(false);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(12,0,0,0));
        treesLabel = new JLabel(forest.getTreesPlanted() + " trees planted");
        timeLabel = new JLabel(forest.getFocusMinutes() + " minutes focused");
        infoPanel.add(treesLabel);
        infoPanel.add(timeLabel);

        add(titleLabel, BorderLayout.NORTH);
        add(infoPanel, BorderLayout.SOUTH);

    }

    /**
     * Updates the displayed statistics of the forest.
     *
     * <p>
     * This method refreshes the labels to reflect
     * the current focus time and number of planted trees.
     * </p>
     */
    public void updateStats () {

        timeLabel.setText(forest.getFocusMinutes() + " minutes focused");
        treesLabel.setText(forest.getTreesPlanted() + " trees planted");
        repaint();

    }

}
