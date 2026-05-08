package ch.hevs.focusForest.ui;

import ch.hevs.focusForest.model.Forest;
import ch.hevs.focusForest.ui.components.ForestCardPanel;
import ch.hevs.focusForest.service.ForestStorage;
import ch.hevs.focusForest.util.FFIcons;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
/**
 * ForestPage displays all the forests created by the user.
 *
 * <p>
 * Each forest is shown as a {@link ForestCardPanel}. The user can:
 * </p>
 * <ul>
 *   <li>Create a new forest using the "+" button</li>
 *   <li>Open a forest to see its plant history (left click)</li>
 *   <li>Delete a forest (right click)</li>
 * </ul>
 *
 * <p>
 * Navigation between pages is handled using a {@link CardLayout}.
 * This class is responsible only for UI interactions and delegates
 * data persistence to {@link ForestStorage}.
 * </p>
 */
public class ForestPage extends JPanel{

    private JPanel cardsContainer;
    private List<Forest> forests;
    private List<ForestCardPanel> forestCards;
    private CardLayout layout;
    private JPanel mainPanel;
    private PlantHistoryPage plantHistoryPage;

    /**
     * Creates the ForestPage.
     *
     * @param forests the list of all existing forests
     * @param layout the CardLayout used to navigate between pages
     * @param mainPanel the main container holding all pages
     * @param plantHistoryPage the page used to display the plant history of a forest
     */
    public ForestPage (List<Forest> forests, CardLayout layout, JPanel mainPanel, PlantHistoryPage plantHistoryPage) {

        this.forests = forests;
        this.forestCards = new ArrayList<>();
        this.layout = layout;
        this.mainPanel = mainPanel;
        this.plantHistoryPage = plantHistoryPage;

        //Layout générale
        setLayout(new BorderLayout(20, 20));
        setBackground(Color.white);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        //North Panel
        JPanel northPanel = new JPanel();
        northPanel.setLayout(new BorderLayout());
        northPanel.setOpaque(false);
        northPanel.setBorder(BorderFactory.createEmptyBorder(12,16,12,16));

        //Panel for title & Subtitle
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titlePanel.setOpaque(false);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));

        //title
        JLabel titleLabel = new JLabel();
        titleLabel.setText("My Forests");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        //Subtitle for panel
        JLabel subtitleLabel = new JLabel();
        subtitleLabel.setText("Your Focus Journey !");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 15));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        //"+" button to add forest
        JButton plusButton = UiButtons.create(FFIcons.loadScaled("plus.png", 30, 30));

        // add of titles & subtitles & Plus Button to main panel
        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);
        northPanel.add(titlePanel,BorderLayout.CENTER);
        northPanel.add(plusButton,BorderLayout.EAST);
        add(northPanel,BorderLayout.NORTH);

        //Cards Container Panel
        cardsContainer = new JPanel();
        cardsContainer.setLayout(new BoxLayout(cardsContainer,BoxLayout.Y_AXIS));
        cardsContainer.setOpaque(false);
        cardsContainer.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));

        //Create a scroll pane
        JScrollPane scrollBar = new JScrollPane(cardsContainer);
        scrollBar.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollBar.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollBar.setOpaque(false);
        scrollBar.setBorder(null);
        scrollBar.getViewport().setOpaque(false);
        add(scrollBar,BorderLayout.CENTER);

        //add of button to create new forest
        plusButton.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                createNewForest();
            }
        });

        // Add existing forests at startup
        for (Forest forest : forests) {
            addCardForForest(forest);
        }

    }
    //Create new Forest
    /**
     * Prompts the user to enter a name and creates a new forest.
     *
     * <p>
     * If the input is empty or cancelled, the creation is aborted.
     * When a forest is created, it is:
     * </p>
     * <ul>
     *   <li>Added to the internal list</li>
     *   <li>Saved to the JSON storage</li>
     *   <li>Displayed immediately in the UI</li>
     * </ul>
     */
    public void createNewForest(){

        String name = JOptionPane.showInputDialog(this,"Enter a name for your forest");
        if (name == null || name.trim().isEmpty()) {
            return;
        }
        String colorHex = pickRandomColor();
        Forest newforest = new Forest(name, 0, 0, colorHex);

        //add Forest to arraylist
        this.forests.add(newforest);

        //save the data in the json file
        ForestStorage.saveForests(this.forests);

        //add Forest Card
        addCardForForest(newforest);

    }
    /**
     * Refreshes all forest cards displayed on the page.
     *
     * <p>
     * This method is typically called after a focus session ends
     * to update statistics such as focus time or number of plants.
     * </p>
     */
    public void refreshCards() {
        for (ForestCardPanel card : forestCards) {
            card.updateStats();
        }
    }

    /**
     * Creates and adds a visual card for a given forest.
     *
     * <p>
     * The card reacts to user interactions:
     * </p>
     * <ul>
     *   <li>Left click: opens the plant history page for this forest</li>
     *   <li>Right click: asks confirmation before deleting the forest</li>
     * </ul>
     *
     * @param forest the forest to display
     */
    public void addCardForForest (Forest forest){
        // Add spacing only between cards (not before the first one)
        if (!forestCards.isEmpty()) {
            cardsContainer.add(Box.createVerticalStrut(12));
        }

        ForestCardPanel card = new ForestCardPanel(forest);
        forestCards.add(card);
        cardsContainer.add(card);

        cardsContainer.revalidate();
        cardsContainer.repaint();

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e2) {

                // Right click → ask for deletion
                if (SwingUtilities.isRightMouseButton(e2)) {
                    int choice = JOptionPane.showConfirmDialog(
                            ForestPage.this,
                            "Do you really want to delete this forest ?",
                            "Delete forest",
                            JOptionPane.YES_NO_OPTION
                    );

                    if (choice == JOptionPane.YES_OPTION) {
                        removeForest(forest, card);
                    }
                    return;
                }

                // Left click → open plant history
                if (SwingUtilities.isLeftMouseButton(e2)) {
                    plantHistoryPage.setCurrentForest(forest);
                    layout.show(mainPanel, "history");
                }
            }
        });
    }

    /**
     * Removes a forest from the application.
     *
     * <p>
     * This method:
     * </p>
     * <ul>
     *   <li>Removes the forest from the data model</li>
     *   <li>Removes the corresponding UI card</li>
     *   <li>Updates the layout</li>
     *   <li>Saves the updated data to JSON</li>
     * </ul>
     *
     * @param forest the forest to remove
     * @param card the UI card associated with the forest
     */
    public void removeForest (Forest forest, ForestCardPanel card){
        //remove Forest from array of forests
        forests.remove(forest);

        // rebuild UI to avoid leftover spacing components (struts)
        rebuildCards();

        //remove forest from json file
        ForestStorage.saveForests(forests);
    }

    private String pickRandomColor() {
        String[] colors = {
                "#78C878", // green
                "#8EC9F3", // blue
                "#F3C98E", // orange
                "#D6A5E3", // purple
                "#F28B82"  // red
        };
        return colors[(int)(Math.random() * colors.length)];
    }

    // We rebuild the list because the UI contains spacing components (VerticalStrut).
    // Removing only the card would leave a leftover strut and create visual gaps.
    private void rebuildCards() {
        cardsContainer.removeAll();
        forestCards.clear();

        for (int i = 0; i < forests.size(); i++) {
            addCardForForest(forests.get(i));
        }

        cardsContainer.revalidate();
        cardsContainer.repaint();
    }

}
