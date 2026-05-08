package ch.hevs.focusForest.ui;

import ch.hevs.phablet.os.ApplicationInterface;

/**
 * Application descriptor for the FocusForest module inside the Phablet OS.
 *
 * <p>
 * This class provides basic metadata required by the Phablet launcher,
 * such as application name, author, version, and logo.
 * </p>
 *
 * <p>
 * It does not contain any business logic or UI code.
 * Its sole purpose is to register FocusForest as a runnable application
 * within the Phablet environment.
 * </p>
 */
public class AppInterfaceFocusForest extends ApplicationInterface {

    /**
     * Creates the FocusForest application descriptor.
     *
     * <p>
     * All metadata fields are initialized here and later used by the
     * Phablet home screen to display the application.
     * </p>
     */
    public AppInterfaceFocusForest() {
        this.name = "Focus Forest";
        this.Author = "Lucas Tornare";
        this.version = 1;
        this.logoFile = "focusForest.png";
    }
}
