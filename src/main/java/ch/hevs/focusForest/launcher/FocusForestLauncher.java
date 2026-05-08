package ch.hevs.focusForest.launcher;

import ch.hevs.focusForest.model.Forest;
import ch.hevs.focusForest.service.ForestStorage;
import ch.hevs.focusForest.ui.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Entry point (factory) for the FocusForest application UI inside the Phablet simulator.
 *
 * <p>
 * This class is responsible for assembling all FocusForest pages (Swing panels),
 * wiring dependencies between them, and returning a single container panel that
 * can be embedded into the global Phablet OS.
 * </p>
 *
 * <p>
 * Navigation between FocusForest pages is handled using a {@link CardLayout}.
 * Each screen is added to a shared {@code mainPanel} with a unique card name.
 * </p>
 *
 * <p>
 * Persistence: forests are loaded once at startup via {@link ForestStorage}.
 * The same {@link java.util.List} instance is shared across pages so all screens
 * always work on the same in-memory data model.
 * </p>
 */
public class FocusForestLauncher {

    /**
     * Creates and returns the complete FocusForest user interface panel.
     *
     * <p>
     * This method:
     * </p>
     * <ul>
     *   <li>Creates the {@link CardLayout} and the main card container</li>
     *   <li>Loads persisted forests from JSON using {@link ForestStorage}</li>
     *   <li>Instantiates all FocusForest pages and wires their dependencies</li>
     *   <li>Registers each page in the card container</li>
     *   <li>Wraps the UI inside a container with a footer navigation bar</li>
     * </ul>
     *
     * <p>
     * The returned panel is ready to be displayed in the Phablet launcher.
     * </p>
     *
     * @return a Swing {@link JPanel} containing the whole FocusForest application UI
     */
    public static JPanel createFocusForestPanel() {

        // CardLayout is used to switch between pages (home, focus, forest list, history).
        CardLayout layout = new CardLayout();
        JPanel mainPanel = new JPanel(layout);

        // Load forests from local JSON storage.
        // This list is shared across all pages to keep a single source of truth in memory.
        List<Forest> forests = ForestStorage.loadForests();

        // Create pages (Swing panels).
        // Some pages require references to other pages or shared data, so we build them here.
        PlantHistoryPage plantHistoryPage = new PlantHistoryPage(layout, mainPanel, forests);
        ForestPage forestPage = new ForestPage(forests, layout, mainPanel, plantHistoryPage);
        FocusPage focusPage = new FocusPage(forests, forestPage);
        HomePage homePage = new HomePage(layout, mainPanel, focusPage, forests);

        // Link pages that need to call back to other pages after construction.
        // This avoids circular constructor dependencies and keeps constructors simpler.
        focusPage.setHomePage(homePage);
        plantHistoryPage.setHomePage(homePage);
        plantHistoryPage.setForestPage(forestPage);

        // Register pages into the CardLayout container with stable card names.
        mainPanel.add(homePage, "home");
        mainPanel.add(focusPage, "focus");
        mainPanel.add(forestPage, "forest");
        mainPanel.add(plantHistoryPage, "history");

        // Final container: mainPanel in the center + footer at the bottom.
        JPanel container = new JPanel(new BorderLayout());
        container.add(mainPanel, BorderLayout.CENTER);
        container.add(new FooterFocusForest(layout, mainPanel), BorderLayout.SOUTH);

        return container;
    }

}
