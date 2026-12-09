package org.mossimo.finalprojectsem3final;

import org.mossimo.finalprojectsem3final.app.AppContext;
import org.mossimo.finalprojectsem3final.app.KeyboardShortcuts;
import org.mossimo.finalprojectsem3final.app.SceneManager;
import org.mossimo.finalprojectsem3final.app.ScreenId;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * The JavaFX application: builds the shared context, opens the splash screen
 * and installs the keyboard shortcuts
 */
public class Main extends Application {
    private static final int MIN_WIDTH = 1000;
    private static final int MIN_HEIGHT = 680;

    /**
     * Called by JavaFX once the toolkit is ready
     *
     * @param stage the primary window supplied by JavaFX
     */
    @Override
    public void start(Stage stage) {
        AppContext context = new AppContext();

        SceneManager sceneManager = new SceneManager(stage, context);

        stage.setMinWidth(MIN_WIDTH);
        stage.setMinHeight(MIN_HEIGHT);

        sceneManager.show(ScreenId.SPLASH);

        KeyboardShortcuts.install(sceneManager.getScene(), context);

        stage.show();
    }

    /**
     * Starts the application directly
     *
     * @param args command line arguments, passed to JavaFX
     */
    public static void main(String[] args) {
        launch(args);
    }
}
