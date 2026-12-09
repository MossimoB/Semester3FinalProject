package org.mossimo.finalprojectsem3final.controller;

import org.mossimo.finalprojectsem3final.app.AppContext;
import org.mossimo.finalprojectsem3final.app.KeyboardShortcuts;
import org.mossimo.finalprojectsem3final.app.SceneManager;
import org.mossimo.finalprojectsem3final.app.ScreenId;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Controller for the About screen
 *
 * <p>Explains every statistic shown in the game in plain words, lists the
 * keyboard shortcuts and shows the credits. Opened from the main menu or with F1
 */
public class AboutController implements SceneManager.ScreenController {
    private static final Map<String, String> STATISTICS = new LinkedHashMap<>();

    static {
        STATISTICS.put("Mean", "Sum of every price divided by how many there are.");
        STATISTICS.put("Median",
                "The middle price once sorted. Unlike the mean, one spike cannot drag it far.");
        STATISTICS.put("Std deviation",
                "The square root of the average squared distance from the mean. How far prices usually sit from average, in dollars.");
        STATISTICS.put("Volatility",
                "Standard deviation as a percentage of the mean, so a $150 company and a $40 one can be compared.");
        STATISTICS.put("Max drop",
                "The worst peak-to-trough fall so far. What you would have lost buying at the best moment and selling at the worst one after it.");
        STATISTICS.put("Range", "The distance between the highest and lowest price.");
        STATISTICS.put("8h average",
                "The gold dashed line on the chart. The mean of the last eight hours, which smooths out hourly noise and shows the trend.");
        STATISTICS.put("Market index",
                "The average total change across all six companies. The number your own return is measured against.");
    }

    @FXML private GridPane statisticsGrid;
    @FXML private GridPane shortcutsGrid;
    @FXML private Label creditsLabel;

    private AppContext context;

    @FXML
    private void initialize() {
        fillGrid(statisticsGrid, STATISTICS);
        fillGrid(shortcutsGrid, KeyboardShortcuts.getHelp());

        creditsLabel.setText(
                "Java 21 and JavaFX 21. Built with Maven, tested with JUnit 5. "
                + "No external APIs, no network access, and no libraries beyond those two: "
                + "the JSON reader and writer used for save games were written for this "
                + "project.\n\n"
                + "Computer Science and Mathematics — Program Development in a Graphical "
                + "Environment.");
    }

    /**
     * Stores the context so the Back button can navigate
     *
     * @param context the shared application state
     */
    @Override
    public void init(AppContext context) {
        this.context = context;
    }

    private void fillGrid(GridPane grid, Map<String, String> entries) {
        grid.getChildren().clear();

        int row = 0;
        for (Map.Entry<String, String> entry : entries.entrySet()) {
            Label term = new Label(entry.getKey());
            term.getStyleClass().addAll("stat-value", "mono");
            term.setMinWidth(112);

            Label meaning = new Label(entry.getValue());
            meaning.getStyleClass().add("muted-text");
            meaning.setWrapText(true);
            meaning.setMaxWidth(540);

            grid.add(term, 0, row);
            grid.add(meaning, 1, row);
            row++;
        }
    }

    @FXML
    private void onBack() {
        context.getSceneManager().goBack(ScreenId.MAIN_MENU);
    }
}
