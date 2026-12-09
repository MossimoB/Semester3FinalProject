package org.mossimo.finalprojectsem3final.app;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Owns the window and moves between screens
 */
public class SceneManager {
    /**
     * Stylesheets, applied to the Scene once and shared by every screen
     */
    private static final String[] STYLESHEETS = {
            "/org/mossimo/finalprojectsem3final/css/base.css",
            "/org/mossimo/finalprojectsem3final/css/components.css",
            "/org/mossimo/finalprojectsem3final/css/charts.css"
    };

    private static final String LIGHT_STYLESHEET =
            "/org/mossimo/finalprojectsem3final/css/light.css";

    private final Stage stage;
    private final AppContext context;
    private Scene scene;

    /**
     * The screen currently on display
     */
    private ScreenId currentScreen;

    /**
     * The screen shown before this one
     *
     * <p>The high scores screen is reachable from both the main menu and the
     * results screen, so a hard-coded Back destination strands whoever came the
     * other way. Remembering one step of history fixes it without building a
     * full navigation stack
     */
    private ScreenId previousScreen;

    /**
      * Creates the manager for the application window
      *
     * @param stage   the application window
     * @param context shared state, which is given a reference back to this manager
     */
    public SceneManager(Stage stage, AppContext context) {
        this.stage = stage;
        this.context = context;
        context.setSceneManager(this);
    }

    /*
            navigation
     */

    /**
     * Loads a screen's FXML, hands the controller the shared context and puts the
     * screen in the window. The first call also creates the scene and attaches the
     * stylesheets
     *
     * @param screen the screen to show
     */
    public void show(ScreenId screen) {
        try {
            Parent root = load(screen);

            if (scene == null) {
                // First screen: build the Scene and attach the stylesheets
                scene = new Scene(root, 1180, 760);
                attachStylesheets();
                stage.setScene(scene);
            } else {
                // Later screens: just swap the root.
                // The Scene and its stylesheets stay exactly as they are
                scene.setRoot(root);
            }

            stage.setTitle(screen.getWindowTitle());

            // Only record it as "previous" if we actually moved
            // Showing the same screen twice must not make Back a no-op loop
            if (currentScreen != null && currentScreen != screen) {
                previousScreen = currentScreen;
            }
            currentScreen = screen;

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Could not load screen " + screen + " from " + screen.getResourcePath()
                            + ". Check that the file exists under src/main/resources and that the "
                            + "fx:controller attribute names a real class.", e);
        }
    }

    /**
     * Loads an FXML file and hands the AppContext to its controller
     *
     * @return the root node of the loaded screen
     */
    private Parent load(ScreenId screen) throws IOException {
        URL location = getClass().getResource(screen.getResourcePath());

        if (location == null) {
            throw new IOException(
                    "FXML not found on the classpath: " + screen.getResourcePath()
                            + "\n  Expected file: src/main/resources" + screen.getResourcePath()
                            + "\n  If the file exists, run 'mvn clean compile' so Maven copies it.");
        }

        FXMLLoader loader = new FXMLLoader(location);
        Parent root = loader.load();

        // Hand over the shared state, if this controller wants it
        Object controller = loader.getController();
        if (controller instanceof ScreenController screenController) {
            screenController.init(context);
        }

        return root;
    }

    /**
     * Attaches every stylesheet that exists and missing ones are skipped
     */
    private void attachStylesheets() {
        for (String path : STYLESHEETS) {
            URL url = getClass().getResource(path);

            if (url != null) {
                scene.getStylesheets().add(url.toExternalForm());
            }
        }
        applyTheme(context.isLightTheme());
    }

    public void applyTheme(boolean light) {
        if (scene == null) {
            return;
        }

        URL url = getClass().getResource(LIGHT_STYLESHEET);
        if (url == null) {
            return;
        }

        String lightCss = url.toExternalForm();
        scene.getStylesheets().remove(lightCss);
        if (light) {
            scene.getStylesheets().add(lightCss);
        }
    }

    /*
            access
     */

    /** {@return the application window} */
    public Stage getStage() {
        return stage;
    }

    /** {@return the single scene the whole application uses} */
    public Scene getScene() {
        return scene;
    }

    /** {@return the screen on display} */
    public ScreenId getCurrentScreen() {
        return currentScreen;
    }

    /**
     * The screen shown before this one, or the given fallback
     */
    public ScreenId getPreviousScreen(ScreenId fallback) {
        return previousScreen == null ? fallback : previousScreen;
    }

    /**
     * Goes back one step, or to the fallback if there is no history
     */
    public void goBack(ScreenId fallback) {
        show(getPreviousScreen(fallback));
    }

    /**
     * Closes the application
     */
    public void quit() {
        stage.close();
    }

    /**
     *  JavaFX calls the controller's {initialize()} method during {loader.load()}, which is before {init()} runs
     *  So at {initialize()} time the context is still null
     *
     * <p>Any controller that needs the AppContext implements it,
     * and load() hands the context over right after the FXML finishes loading
     *
     *  <p>Getting this backwards produces a NullPointerException
     */
    public interface ScreenController {

        /**
         * Called once, after the FXML has loaded
         *
         * <p>Anything that needs a shared state (loading data, starting the clock, drawing charts)
         *
         * @param context the shared application state
         */
        void init(AppContext context);
    }
}
