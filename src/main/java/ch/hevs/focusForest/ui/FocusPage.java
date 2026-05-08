package ch.hevs.focusForest.ui;

import ch.hevs.focusForest.model.Forest;
import ch.hevs.focusForest.model.Plant;
import ch.hevs.focusForest.model.PlantType;
import ch.hevs.focusForest.service.ForestStorage;
import ch.hevs.focusForest.util.FFIcons;
import ch.hevs.focusForest.util.FFSound;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;

import static ch.hevs.focusForest.ui.UiButtons.create;

/**
 * FocusPage represents the focus session screen of the FocusForest application.
 *
 * <p>
 * This page allows the user to:
 * </p>
 * <ul>
 *   <li>Select a forest</li>
 *   <li>Choose a plant type to grow</li>
 *   <li>Start, pause or cancel a focus timer</li>
 *   <li>Visually follow the growth of a plant during the session</li>
 * </ul>
 *
 * <p>
 * When a session finishes, this page updates the model, persists data,
 * and notifies other UI components to refresh their state.
 * </p>
 */
public class FocusPage extends JPanel {

    //Timer & Session
    private int remainingSeconds;
    private Timer swingTimer;
    private JLabel timerLabel;
    private int sessionDurationSeconds;
    private ForestPage forestPage;

    //Icon and Button
    private JButton playButton;
    private JButton cancelButton;
    private ImageIcon playIcon;
    private ImageIcon pauseIcon;


    //Forests
    private List<Forest> forests;
    private Forest currentForest;
    private HomePage homePage;
    private Plant currentPlant;

    //Image selector
    private int currentImageIndex = 0;
    private PlantType[] plantTypes = PlantType.values();
    private JLabel typePlanted;

    //Growth image for tree during the timer
    private ImageIcon smallTreeIcon;
    private ImageIcon mediumTreeIcon;
    private ImageIcon bigTreeIcon;

    /**
     * Creates the FocusPage.
     *
     * <p>
     * This constructor initializes the complete UI, including:
     * </p>
     * <ul>
     *   <li>timer display</li>
     *   <li>plant selector</li>
     *   <li>play / pause / cancel controls</li>
     * </ul>
     *
     * <p>
     * It also configures the Swing timer that drives the focus session logic.
     * </p>
     *
     * @param forests shared list of forests
     * @param forestPage page used to refresh forest statistics after a session
     */
    public FocusPage(List<Forest> forests,ForestPage forestPage) {
        //Forest
        this.forests = forests;
        this.forestPage = forestPage;

        //Layout général
        setLayout(new BorderLayout(20, 20));
        setBackground(Color.white);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        //Panel for title & Subtitle
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titlePanel.setOpaque(false);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));

        //Title for panel
        JLabel titleLabel = new JLabel();
        titleLabel.setText("Focus Mode");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        //Subtitle for panel
        JLabel subtitleLabel = new JLabel();
        subtitleLabel.setText("Stay focused, your tree is growing !");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 15));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        //add title to panel
        add(titlePanel, BorderLayout.NORTH);
        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);

        //Center Panel
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center,BoxLayout.Y_AXIS));

        //Image selector
        JPanel ImageSelector = new JPanel();
        ImageSelector.setOpaque(false);
        ImageSelector.setLayout(new BoxLayout(ImageSelector,BoxLayout.X_AXIS));

        //Arrow to switch between different Images
        ImageIcon leftArrowIcon  = FFIcons.loadScaled("leftArrow.png", 60, 60);
        ImageIcon rightArrowIcon = FFIcons.loadScaled("rightArrow.png", 60, 60);
        JButton leftArrowButton = UiButtons.create(leftArrowIcon);
        JButton rightArrowButton = UiButtons.create(rightArrowIcon);

        // Pile centered to stack circle & trees
        /*
        OverlayLayout is used to stack multiple components on top of each other while keeping them centered.
        In FocusPage, it allows the circular background, the plant image, and the timer to be visually aligned and layered without manual positioning.
        This approach avoids absolute positioning and ensures the UI remains responsive and consistent across different screen sizes.
         */
        JPanel pile = new JPanel();
        pile.setOpaque(false);
        pile.setLayout(new OverlayLayout(pile)); // stack in center
        pile.setAlignmentX(Component.CENTER_ALIGNMENT);

        //circle
        ImageIcon circleIcon = FFIcons.loadScaled("circle.png", 350, 350
        );
        JLabel ring = new JLabel(circleIcon);;
        ring.setAlignmentX(0.5f); // required by OverlayLayout
        ring.setAlignmentY(0.5f);
        pile.add(ring);

        //Creation of picture of tree during the timer
        smallTreeIcon  = FFIcons.loadScaled("smallTree.png", 120, 120);
        mediumTreeIcon = FFIcons.loadScaled("mediumTree.png", 150, 150);
        bigTreeIcon    = FFIcons.loadScaled("bigTree.png", 200, 200);

        //typePlant planted
        typePlanted = new JLabel( plantTypes[0].createIcon(150) );
        typePlanted.setAlignmentX(0.5f);
        typePlanted.setAlignmentY(0.5f);
        pile.add(typePlanted);

        //Timer
        timerLabel = new JLabel("25:00",SwingConstants.CENTER);
        timerLabel.setFont(new Font("Arial", Font.BOLD, 44));
        timerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // assemble Panel for circle + tree + timer & arrows
        center.add(Box.createVerticalGlue());
        ImageSelector.add(leftArrowButton);
        ImageSelector.add(Box.createHorizontalStrut(10));
        ImageSelector.add(pile);
        ImageSelector.add(Box.createHorizontalStrut(10));
        ImageSelector.add(rightArrowButton);
        center.add(ImageSelector);
        center.add(Box.createVerticalStrut(16));
        center.add(timerLabel);
        center.add(Box.createVerticalGlue());
        add(center, BorderLayout.CENTER);

        //Left Button to change the image of the plant to grow
        leftArrowButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (remainingSeconds > 0) {
                    return;
                }

                currentImageIndex--;
                if (currentImageIndex < 0) {
                    currentImageIndex = plantTypes.length - 1;
                }

                changePlanttoGrow(typePlanted);
            }
        });

        //Right Button to change the image of the plant to grow
        rightArrowButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (remainingSeconds > 0) {
                    return;
                }

                currentImageIndex++;
                if (currentImageIndex >= plantTypes.length) {
                    currentImageIndex = 0;
                }

                changePlanttoGrow(typePlanted);
            }
        });


        //rescaling icon play & cancel
        playIcon   = FFIcons.loadScaled("play.png", 60, 60);
        ImageIcon cancelIcon = FFIcons.loadScaled("cancel.png", 40, 40);
        pauseIcon  = FFIcons.loadScaled("pause.png", 60, 60);

        //Button "Play" & "Cancel"
        playButton = UiButtons.create(playIcon);
        cancelButton = UiButtons.create(cancelIcon);

        JPanel handleTimer = new JPanel(new GridLayout(1, 3, 12, 0));
        handleTimer.setBorder(BorderFactory.createEmptyBorder(10,12,10,12));
        handleTimer.setOpaque(false);
        handleTimer.add(new JLabel());
        handleTimer.add(playButton);
        handleTimer.add(cancelButton);
        add(handleTimer,BorderLayout.SOUTH);

        //swing timer
        swingTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (remainingSeconds > 0) {
                    remainingSeconds--;
                    timerLabel.setText(formatTime(remainingSeconds));

                    //update the plant image according to the progression of the timer
                    updatePlantGrowth();

                }
                // Session finished:
                // - stop timer + play sound
                // - persist the new plant in the current forest (stats + history)
                // - save to JSON
                // - notify UI pages (HomePage + ForestPage) to refresh
                else {
                    swingTimer.stop();
                    FFSound.play("sonnerie.wav");
                    JOptionPane.showMessageDialog(
                            FocusPage.this,
                            "Your focus session is finished!",
                            "Session finished",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    //stop the alarm once the user close the pop-up
                    FFSound.stop();
                    //set the new image of the plant that has been grown
                    PlantType selectedType = plantTypes[currentImageIndex];
                    typePlanted.setIcon(selectedType.createIcon(150));
                    //input of the values focus time & trees planted
                    int minutes = sessionDurationSeconds / 60;
                    currentForest.setFocusMinutes(currentForest.getFocusMinutes()+minutes);
                    currentForest.setTreesPlanted(currentForest.getTreesPlanted() + 1);
                    //add plant to the forest
                    createPlant(minutes, plantTypes[currentImageIndex], LocalDate.now());
                    currentForest.addPlant(currentPlant);
                    forestPage.refreshCards();
                    //save the data of the forests into the json file
                    ForestStorage.saveForests(forests);

                    if (homePage != null) {
                        // Update the UI numbers first (trees + focus minutes)
                        homePage.refreshStats();

                        // Then generate a new encouragement based on the latest stats
                        homePage.requestEncouragementUpdate();
                    }
                    playButton.setIcon(playIcon);

                }
            }
        });

        //play button to start timer
        playButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                if (swingTimer.isRunning()) {
                    swingTimer.stop();
                    playButton.setIcon(playIcon);
                    return;
                }

                if (remainingSeconds > 0) {
                    swingTimer.start();
                    playButton.setIcon(pauseIcon);
                    return;
                }

                // remainingSeconds <= 0 : start a new session
                String chosenForest = selectForest();
                if (chosenForest == null) {
                    return;
                }

                for (int i = 0; i < forests.size(); i++) {
                    if (forests.get(i).getName().equals(chosenForest)) {
                        startSession(forests.get(i));
                        return;
                    }
                }
            }
        });

        // Cancel, stop the timer
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                swingTimer.stop();
                remainingSeconds = 0;
                sessionDurationSeconds = 0;
                timerLabel.setText("25:00");
                playButton.setIcon(playIcon);
                //set the image back of the forest
                PlantType selectedType = plantTypes[currentImageIndex];
                typePlanted.setIcon(selectedType.createIcon(150));
            }
        });
    }

    //Pop up for setting the timer
    private int askFocusDuration() {
        String input = JOptionPane.showInputDialog(this, "Focus duration (mm:ss or minutes):");

        //if User cancelled input
        if (input == null) {
            return -1; // default duration
        }

        //if user left the input empty
        input = input.trim();
        if (input.isEmpty()) {
            return -1;
        }

        try {
                //User input format "mm:ss" like "10:30"
                if (input.contains(":")) {
                    String[] parts = input.split(":");
                    if (parts.length != 2) {
                        return -1;
                    }
                    int minutes = Integer.parseInt(parts[0].trim());
                    int seconds = Integer.parseInt(parts[1].trim());

                    if (minutes < 0 || seconds < 0 || seconds >= 60) {
                        return -1;
                    }
                    return minutes * 60 + seconds;
                }

                //User input minutes, like "25"
                int minutes = Integer.parseInt(input);//convert string to int
                if (minutes <= 0) {
                    return -1;
                }
                return minutes * 60;

        } catch (NumberFormatException e) {
                //invalid format
                return -1;
            }
    }

    //format the timer
    private String formatTime(int totalSeconds) {
        int m = totalSeconds / 60;
        int s = totalSeconds % 60;
        return String.format("%02d:%02d", m, s);
    }

    /**
     * Starts a focus session for the selected forest.
     *
     * <p>
     * This method:
     * </p>
     * <ul>
     *   <li>asks the user for a focus duration</li>
     *   <li>initializes the timer</li>
     *   <li>updates the UI state</li>
     * </ul>
     *
     * @param currentForest the forest selected by the user
     */
    public void startSession(Forest currentForest) {
        // If a timer is running, stop it
        if (swingTimer.isRunning()) {
            swingTimer.stop();
        }

        // Ask user for duration
        int seconds = askFocusDuration();

        // If user cancel before launching the timer
        if (seconds == -1) {
            return;
        }

        //define the forest
        this.currentForest = currentForest;

        // set session duration in seconds
        sessionDurationSeconds = seconds;
        remainingSeconds = sessionDurationSeconds;

        //format the UI with text and icon
        timerLabel.setText(formatTime(remainingSeconds));
        swingTimer.start();
        playButton.setIcon(pauseIcon);
    }

    /**
     * Prompts the user to select a forest before starting a focus session.
     *
     * @return the selected forest name, or {@code null} if cancelled
     */
    public String selectForest(){
        if(forests.isEmpty()){
            JOptionPane.showMessageDialog(null, "You have no forest yet !");
            return null;
        }

        String [] names = new String[forests.size()];
        for(int i = 0; i < forests.size(); i++){
            names[i] = forests.get(i).getName();
        }

        Object result = JOptionPane.showInputDialog(null,
                "Select a forest to start a focus session :",
                "Select Forest",
                JOptionPane.PLAIN_MESSAGE,
                null,
                names,
                names[0]);
        return (String) result;
    }

    //needed to use UI HomePage in class "FocusForestLauncher"
    public void setHomePage (HomePage homePage){
        this.homePage = homePage;
    }

    /**
     * Updates the displayed plant icon based on the selected plant type.
     */
    private void changePlanttoGrow(JLabel plantLabel){
        PlantType selectedType = plantTypes[currentImageIndex];
        plantLabel.setIcon(selectedType.createIcon(150));
    }

    /**
     * Creates a new plant representing a completed focus session.
     */
    private void createPlant (int duration, PlantType type, LocalDate localDate){
        this.currentPlant = new Plant(duration, type, localDate);
    }

    /**
     * Updates the plant image during the focus session to reflect growth progress.
     *
     * <p>
     * The session is visually divided into three stages:
     * </p>
     * <ul>
     *   <li>start</li>
     *   <li>middle</li>
     *   <li>end</li>
     * </ul>
     */
    private void updatePlantGrowth() {

        if (sessionDurationSeconds <= 0) {
            return;
        }

        //determine how much time has elapsed
        int elapsed = sessionDurationSeconds - remainingSeconds;

        //to define step during the timer
        int step1 = sessionDurationSeconds / 3;        //after 1/3 time
        int step2 = (sessionDurationSeconds * 2) / 3;  //after 2/3 time

        if (elapsed < step1) {
            // stage 1 - just started
            typePlanted.setIcon(smallTreeIcon);
        } else if (elapsed < step2) {
            // stage 2 - middle
            typePlanted.setIcon(mediumTreeIcon);
        } else {
            // stage 3 - nearly finished
            typePlanted.setIcon(bigTreeIcon);
        }
    }

}
