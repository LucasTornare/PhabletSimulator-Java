package ch.hevs.focusForest.ui;

import ch.hevs.focusForest.model.Forest;
import ch.hevs.focusForest.service.ForestStorage;
import ch.hevs.focusForest.model.Plant;
import ch.hevs.focusForest.util.FFIcons;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * PlantHistoryPage displays the list of focus sessions (plants)
 * belonging to a specific forest.
 *
 * <p>
 * Each plant represents a completed focus session and shows:
 * </p>
 * <ul>
 *   <li>The plant type</li>
 *   <li>The focus duration</li>
 *   <li>The session date</li>
 * </ul>
 *
 * <p>
 * The user can delete a focus session using a right click.
 * Navigation between pages is handled using a {@link CardLayout}.
 * </p>
 */

public class PlantHistoryPage extends JPanel {

    //Layout manager
    private CardLayout layout;
    private JPanel mainPanel;
    private Forest currentForest;
    private JPanel plantListPanel;
    private List<Forest> forests; //to remove a focus session and handle plant list refresh
    //to refresh the stat of the home and forest page when a focus session is deleted
    private HomePage homePage;
    private ForestPage forestPage;

    //Title
    private JLabel titleLabel;

    /**
     * Creates the PlantHistoryPage.
     *
     * @param layout the CardLayout used to navigate between pages
     * @param mainPanel the main container holding all application pages
     * @param forests the list of all forests (used for persistence updates)
     */

    public PlantHistoryPage(CardLayout layout, JPanel mainPanel,List<Forest> forests){
        this.layout = layout;
        this.mainPanel = mainPanel;
        this.forests = forests;

        //Layout général
        setLayout(new BorderLayout(20, 20));
        setBackground(Color.white);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        //North Panel
        JPanel northPanel = new JPanel();
        northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.X_AXIS));
        northPanel.setOpaque(false);
        northPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        //TitlePanel for title & Subtitle
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new GridLayout(2, 1));
        titlePanel.setOpaque(false);

        //Title for panel
        titleLabel = new JLabel();
        titleLabel.setText("Forest:");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        //Subtitle for panel
        JLabel subtitleLabel = new JLabel();
        subtitleLabel.setText("What have you planted !");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 15));
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);

        //back button to return to forest page
        ImageIcon backIcon = FFIcons.loadScaled("back.png", 30, 30);
        JButton backButton = UiButtons.create(backIcon);

        //to create space between title and back button
        Component rightSpacer = Box.createHorizontalStrut(backIcon.getIconWidth());

        //add title to Northpanel
        northPanel.add(backButton);
        northPanel.add(Box.createHorizontalGlue());
        northPanel.add(titlePanel);
        northPanel.add(Box.createHorizontalGlue());
        northPanel.add(rightSpacer);
        add(northPanel, BorderLayout.NORTH);

        //add plant list panel
        plantListPanel = new JPanel();
        plantListPanel.setLayout(new BoxLayout(plantListPanel, BoxLayout.Y_AXIS));
        plantListPanel.setOpaque(false);

        //Create a scroll pane
        JScrollPane scrollBar = new JScrollPane(plantListPanel);
        scrollBar.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollBar.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollBar.setOpaque(false);
        scrollBar.setBorder(null);
        scrollBar.getViewport().setOpaque(false);
        add(scrollBar,BorderLayout.CENTER);

        //button to go back to the ForestPage
        backButton.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                layout.show(mainPanel, "forest");
            }
        });
    }

    /**
     * Sets the forest whose focus history should be displayed.
     *
     * <p>
     * This method updates the title and refreshes the plant list.
     * </p>
     *
     * @param forest the selected forest
     */
    public void setCurrentForest(Forest forest) {
        this.currentForest = forest;
        titleLabel.setText("Forest: " + forest.getName());

        refreshPlantList();
    }

    /**
     * Refreshes the list of plants displayed on the page.
     *
     * <p>
     * The list is rebuilt entirely from the current forest data
     * to ensure consistency with the model.
     * </p>
     */
    private void refreshPlantList() {

        //reset panel
        plantListPanel.removeAll();

        if (currentForest == null){
            return;
        }

        // Iterates plants; populates panel with plant details; handles clicks
        for (Plant plant : currentForest.getPlants()) {

            //Line Panel
            JPanel row = new JPanel();
            row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
            row.setOpaque(true);
            row.setBackground(new Color(245, 245, 245));
            row.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            row.setAlignmentX(Component.CENTER_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60)); //to maximize the height of the row

            // icon based on plant type
            ImageIcon icon = plant.getType().createIcon(35);
            JLabel iconLabel = new JLabel(icon);
            iconLabel.setAlignmentY(Component.CENTER_ALIGNMENT);
            row.add(iconLabel);
            row.add(Box.createHorizontalStrut(15)); //space between icon and text

            // text panels
            JLabel typeLabel = new JLabel("Type: " + plant.getType());
            JLabel durationLabel = new JLabel("Duration: " + plant.getDuration() + " min");
            JLabel dateLabel = new JLabel("Date: " + plant.getLocalDate());

            typeLabel.setAlignmentY(Component.CENTER_ALIGNMENT);
            durationLabel.setAlignmentY(Component.CENTER_ALIGNMENT);
            dateLabel.setAlignmentY(Component.CENTER_ALIGNMENT);

            row.add(typeLabel);
            row.add(Box.createHorizontalStrut(20));
            row.add(durationLabel);
            row.add(Box.createHorizontalStrut(20));
            row.add(dateLabel);

            row.add(Box.createHorizontalGlue());

            plantListPanel.add(row);
            plantListPanel.add(Box.createVerticalStrut(10));

            //to get the plant for this row
            Plant plantForRow = plant;

            row.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e2) {

                    // Right click → ask for deletion
                    if (SwingUtilities.isRightMouseButton(e2)) {
                        int choice = JOptionPane.showConfirmDialog(
                                PlantHistoryPage.this,
                                "Do you really want to delete this focus session ?",
                                "Delete focus session",
                                JOptionPane.YES_NO_OPTION
                        );

                        if (choice == JOptionPane.YES_OPTION) {
                            removeFocusSession(plantForRow);
                        }
                        return;
                    }

                    //Left click → nothing for now
                    if (SwingUtilities.isLeftMouseButton(e2)) {
                        return;
                    }
                }
            });

        }

        plantListPanel.revalidate();
        plantListPanel.repaint();
    }

    /**
     * Removes a focus session (plant) from the current forest.
     *
     * <p>
     * This method updates:
     * </p>
     * <ul>
     *   <li>The forest data model</li>
     *   <li>The UI list</li>
     *   <li>The persisted JSON storage</li>
     *   <li>The statistics displayed on other pages</li>
     * </ul>
     *
     * @param plantForRow the plant (focus session) to remove
     */
    private void removeFocusSession (Plant plantForRow) {

        if (homePage != null) {
            homePage.refreshStats();
        }
        if (forestPage != null) {
            forestPage.refreshCards();
        }


        //update the current forest to remove the plant
        currentForest.removePlant(plantForRow);

        //update UI and recalculate to make sure everything works fine
        refreshPlantList();

        //remove forest from json file and save it
        ForestStorage.saveForests(forests);

        //refresh stats on different pages
        homePage.refreshStats();
        forestPage.refreshCards();
    }
    /**
     * Sets the HomePage reference to allow statistics refresh.
     *
     * @param homePage the HomePage instance
     */
    public void setHomePage(HomePage homePage) {
        this.homePage = homePage;
    }

    /**
     * Sets the ForestPage reference to allow forest cards refresh.
     *
     * @param forestPage the ForestPage instance
     */
    public void setForestPage(ForestPage forestPage) {
        this.forestPage = forestPage;
    }

}
