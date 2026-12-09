package org.mossimo.finalprojectsem3final.app;

import org.mossimo.finalprojectsem3final.model.Difficulty;
import org.mossimo.finalprojectsem3final.model.Game;

/**
 * Shared application state, passed to every screen as it opens
 */
public class AppContext {

    private Game currentGame;

    /**
     * The difficulty chosen on the main menu, remembered between screens
     */
    private Difficulty selectedDifficulty = Difficulty.NORMAL;

    private double clockSpeed = 1.0;

    private boolean eventsEnabled = true;

    /**
     * Navigation set once by Main at startup
     *
     * Controllers navigate through the context rather than each holding
     * their own reference to the Stage
     */
    private SceneManager sceneManager;

    /**
     * Starts a new game with the selected difficulty and event setting
     *
     * @return the new game, which also becomes the current game
     */
    public Game startNewGame() {
        currentGame = Game.newGame(selectedDifficulty, eventsEnabled);
        return currentGame;
    }

    /**
     * Starts a new game from a fixed seed, so a market can be replayed
     *
     * @param seed the random seed
     * @return the new game, which also becomes the current game
     */
    public Game startSeededGame(long seed) {
        currentGame = Game.seeded(selectedDifficulty, seed, eventsEnabled);
        return currentGame;
    }

    /** @return true if a game has been started or loaded */
    public boolean hasGame() {
        return currentGame != null;
    }

    /**
     * @return the current game
     * @throws IllegalStateException if no game has been started, which means a screen was opened too early
     */
    public Game requireGame() {
        if (currentGame == null) {
            throw new IllegalStateException(
                    "No game in progress. A screen asked for the Game before New Game was pressed.");
        }
        return currentGame;
    }

    /** @return the current game, or null if there is none */
    public Game getCurrentGame() {
        return currentGame;
    }

    /** @param game the game to make current, used after loading a save */
    public void setCurrentGame(Game game) {
        this.currentGame = game;
    }

    /** @return the difficulty chosen on the main menu */
    public Difficulty getSelectedDifficulty() {
        return selectedDifficulty;
    }

    /** @param difficulty the difficulty chosen on the main menu */
    public void setSelectedDifficulty(Difficulty difficulty) {
        this.selectedDifficulty = difficulty;
    }

    /** @return the clock speed multiplier chosen in the settings */
    public double getClockSpeed() {
        return clockSpeed;
    }

    /** @param clockSpeed the clock speed multiplier, for example 2.0 */
    public void setClockSpeed(double clockSpeed) {
        this.clockSpeed = clockSpeed;
    }

    /** @return true if new games should include news events */
    public boolean isEventsEnabled() {
        return eventsEnabled;
    }

    /** @param eventsEnabled whether new games should include news events */
    public void setEventsEnabled(boolean eventsEnabled) {
        this.eventsEnabled = eventsEnabled;
    }

    /** @return the navigation object for the window */
    public SceneManager getSceneManager() {
        return sceneManager;
    }

    /** @param sceneManager the navigation object, set once at start-up */
    public void setSceneManager(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    /**
     * Shortcut, so controllers can write {context.show(ScreenId.DASHBOARD)}
     */
    public void show(ScreenId screen) {
        sceneManager.show(screen);
    }
}
