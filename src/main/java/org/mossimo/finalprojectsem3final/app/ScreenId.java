package org.mossimo.finalprojectsem3final.app;

public enum ScreenId {
    SPLASH("splash.fxml", "StockSim"),

    MAIN_MENU("main-menu.fxml", "StockSim"),

    DASHBOARD("dashboard.fxml", "StockSim - Trading"),

    PORTFOLIO("portfolio.fxml", "StockSim - Portfolio"),

    RESULTS("results.fxml", "StockSim - Results"),

    HIGH_SCORES("high-scores.fxml", "StockSim - High Scores"),

    SETTINGS("settings.fxml", "StockSim - Settings"),

    ABOUT("about.fxml", "StockSim - About");

    private static final String VIEW_FOLDER = "/org/mossimo/finalprojectsem3final/view/";

    private final String fileName;
    private final String windowTitle;

    ScreenId(String fileName, String windowTitle) {
        this.fileName = fileName;
        this.windowTitle = windowTitle;
    }

    public String getResourcePath() {
        return VIEW_FOLDER + fileName;
    }

    public String getFileName() {
        return fileName;
    }

    public String getWindowTitle() {
        return windowTitle;
    }
}
