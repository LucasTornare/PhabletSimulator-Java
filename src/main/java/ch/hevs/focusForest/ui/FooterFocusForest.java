    package ch.hevs.focusForest.ui;

    import ch.hevs.focusForest.util.FFIcons;

    import javax.swing.*;
    import java.awt.*;
    import java.awt.event.ActionEvent;
    import java.awt.event.ActionListener;

    /**
     * FooterFocusForest is the bottom navigation bar of the application.
     *
     * <p>
     * It provides three navigation buttons (Home, Focus, Forest) and switches
     * pages using the {@link CardLayout} on the provided main panel.
     * </p>
     */
    public class FooterFocusForest extends JPanel {

        /**
         * Creates the footer navigation bar.
         *
         * @param layout the CardLayout controlling page navigation
         * @param mainPanel the main container holding all pages
         */
        public FooterFocusForest(CardLayout layout, JPanel mainPanel) {
            setLayout(new BorderLayout(20, 20));
            setBackground(Color.white);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.black),
                    BorderFactory.createEmptyBorder(20, 20, 20, 20)
            ));


            //footer
            JPanel panelButtons = new JPanel(new GridLayout(1,3,12,0));
            panelButtons.setOpaque(false);
            add(panelButtons);

            // icons
            ImageIcon homeIcon   = FFIcons.loadScaled("home.png", 20, 20);
            ImageIcon studyIcon  = FFIcons.loadScaled("study.png", 20, 20);
            ImageIcon forestIcon = FFIcons.loadScaled("forest.png", 20, 20);

            JButton homeButton = UiButtons.createNav("Home", homeIcon);
            JButton focusButton = UiButtons.createNav("Focus", studyIcon);
            JButton forestButton = UiButtons.createNav("Forest", forestIcon);

            panelButtons.add(homeButton);
            panelButtons.add(focusButton);
            panelButtons.add(forestButton);

            homeButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    layout.show(mainPanel, "home");
                }
            });

            focusButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    layout.show(mainPanel, "focus");
                }
            });

            forestButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    layout.show(mainPanel, "forest");
                }
            });
        }

    }
