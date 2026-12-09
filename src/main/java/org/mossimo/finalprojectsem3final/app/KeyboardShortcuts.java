package org.mossimo.finalprojectsem3final.app;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Application-wide keyboard shortcuts
 *
 * <p>Navigation keys are handled here directly. Keys whose meaning depends on the
 * current screen (play, speed, save) are looked up in a table that each screen
 * fills in with {@link #register} when it opens
 */
public final class KeyboardShortcuts {
    private static final Map<String, String> HELP = new LinkedHashMap<>();

    static {
        HELP.put("Space", "Play or pause the simulation");
        HELP.put("S", "Cycle the clock speed");
        HELP.put("P", "Open the portfolio screen");
        HELP.put("M", "Back to the main menu");
        HELP.put("H", "Open the high scores");
        HELP.put("Ctrl + S", "Save the game in progress");
        HELP.put("Esc", "Go back one screen");
        HELP.put("F1", "Open this About screen");
    }

    private KeyboardShortcuts() {
    }

    /**
     * Attaches the shortcut handler to the scene
     *
     * <p>Keys are ignored while a text field has focus so typing a quantity never
     * triggers a shortcut
     *
     * @param scene   the single scene the whole application uses
     * @param context shared state, used to reach the scene manager and the game
     */
    public static void install(Scene scene, AppContext context) {
        Map<KeyCode, Runnable> actions = new HashMap<>();

        actions.put(KeyCode.P, () -> navigate(context, ScreenId.PORTFOLIO));
        actions.put(KeyCode.M, () -> navigate(context, ScreenId.MAIN_MENU));
        actions.put(KeyCode.H, () -> navigate(context, ScreenId.HIGH_SCORES));
        actions.put(KeyCode.F1, () -> navigate(context, ScreenId.ABOUT));

        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (isTyping(scene)) {
                return;
            }

            if (event.isControlDown() && event.getCode() == KeyCode.S) {
                fireScreenAction(context, ScreenAction.SAVE);
                event.consume();
                return;
            }

            if (event.isControlDown() || event.isAltDown() || event.isMetaDown()) {
                return;
            }

            switch (event.getCode()) {
                case SPACE -> {
                    fireScreenAction(context, ScreenAction.PLAY_PAUSE);
                    event.consume();
                }
                case S -> {
                    fireScreenAction(context, ScreenAction.SPEED);
                    event.consume();
                }
                case ESCAPE -> {
                    context.getSceneManager().goBack(ScreenId.MAIN_MENU);
                    event.consume();
                }
                default -> {
                    Runnable action = actions.get(event.getCode());
                    if (action != null) {
                        action.run();
                        event.consume();
                    }
                }
            }
        });
    }

    private static boolean isTyping(Scene scene) {
        return scene.getFocusOwner() instanceof javafx.scene.control.TextInputControl;
    }

    private static void navigate(AppContext context, ScreenId screen) {
        SceneManager manager = context.getSceneManager();

        if (manager.getCurrentScreen() == screen) {
            return;
        }

        if (screen == ScreenId.PORTFOLIO && !context.hasGame()) {
            return;
        }

        manager.show(screen);
    }

    /** Actions that only make sense on some screens */
    public enum ScreenAction {
        /** Space starts or pauses the clock */
        PLAY_PAUSE,
        /** S changes the clock speed */
        SPEED,
        /** Ctrl+S saves the game */
        SAVE
    }

    private static final Map<ScreenAction, Runnable> SCREEN_ACTIONS =
            new HashMap<>();

    /**
     * Lets the current screen say what a screen action does
     *
     * @param action  which key action to bind
     * @param handler code to run when the key is pressed
     */
    public static void register(ScreenAction action, Runnable handler) {
        SCREEN_ACTIONS.put(action, handler);
    }

    /** Removes every screen action, called when a screen is replaced */
    public static void clearAll() {
        SCREEN_ACTIONS.clear();
    }

    private static void fireScreenAction(AppContext context, ScreenAction action) {
        Runnable handler = SCREEN_ACTIONS.get(action);
        if (handler != null) {
            handler.run();
        }
    }

    /** {@return key name to description pairs, in display order, for the About screen} */
    public static Map<String, String> getHelp() {
        return new LinkedHashMap<>(HELP);
    }
}
