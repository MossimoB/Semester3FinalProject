package org.mossimo.finalprojectsem3final.app;

/**
 * Every screen the application can show, with its FXML file and window title
 *
 * <p>The scene manager looks screens up here, so adding a screen means adding
 * one constant and one FXML file
 */
public enum ScreenId {
    /** Loading screen shown once at start-up */
    SPLASH("splash.fxml", "StockSim"),

    /** Difficulty picker and the entry point to every other screen */
    MAIN_MENU("main-menu.fxml", "StockSim"),

    /** The trading screen: market table, charts, trade panel and clock */
    DASHBOARD("dashboard.fxml", "StockSim - Trading"),

    /** Open positions and the full trade history */
    PORTFOLIO("portfolio.fxml", "StockSim - Portfolio"),

    /** End-of-game verdict, statistics and achievements */
    RESULTS("results.fxml", "StockSim - Results"),

    /** Best finished games, ranked */
    HIGH_SCORES("high-scores.fxml", "StockSim - High Scores"),

    /** Game preferences and saved-data management */
    SETTINGS("settings.fxml", "StockSim - Settings"),

    /** Help screen that explains the controls and the maths */
    ABOUT("about.fxml", "StockSim - About");

    private static final String VIEW_FOLDER = "/org/mossimo/finalprojectsem3final/view/";

    private final String fileName;
    private final String windowTitle;

    ScreenId(String fileName, String windowTitle) {
        this.fileName = fileName;
        this.windowTitle = windowTitle;
    }

    /** {@return the classpath location of this screen's FXML file} */
    public String getResourcePath() {
        return VIEW_FOLDER + fileName;
    }

    /** {@return the bare FXML file name, without the folder} */
    public String getFileName() {
        return fileName;
    }

    /** {@return the text shown in the window's title bar} */
    public String getWindowTitle() {
        return windowTitle;
    }
}
