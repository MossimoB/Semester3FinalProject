package org.mossimo.finalprojectsem3final.app;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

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

    public enum ScreenAction {
        PLAY_PAUSE, SPEED, SAVE
    }

    private static final Map<ScreenAction, Runnable> SCREEN_ACTIONS =
            new HashMap<>();

    public static void register(ScreenAction action, Runnable handler) {
        SCREEN_ACTIONS.put(action, handler);
    }

    public static void clearAll() {
        SCREEN_ACTIONS.clear();
    }

    private static void fireScreenAction(AppContext context, ScreenAction action) {
        Runnable handler = SCREEN_ACTIONS.get(action);
        if (handler != null) {
            handler.run();
        }
    }

    public static Map<String, String> getHelp() {
        return new LinkedHashMap<>(HELP);
    }
}
