package org.mossimo.finalprojectsem3final.controller;

import org.mossimo.finalprojectsem3final.app.AppContext;
import org.mossimo.finalprojectsem3final.app.SceneManager;
import org.mossimo.finalprojectsem3final.app.ScreenId;
import org.mossimo.finalprojectsem3final.model.Difficulty;
import org.mossimo.finalprojectsem3final.persistence.HighScoreService;
import org.mossimo.finalprojectsem3final.persistence.SaveGameService;
import org.mossimo.finalprojectsem3final.ui.ClockSpeed;
import org.mossimo.finalprojectsem3final.ui.Dialogs;
import org.mossimo.finalprojectsem3final.util.Formatters;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

/**
 * The settings screen
 */
public class SettingsController implements SceneManager.ScreenController{

    @FXML private ComboBox<Difficulty> difficultyCombo;
    @FXML private Label difficultyDescription;
    @FXML private Label difficultyTargets;

    @FXML private ComboBox<ClockSpeed> speedCombo;
    @FXML private CheckBox eventsCheckBox;
    @FXML private CheckBox lightThemeCheckBox;

    @FXML private Label saveStatusLabel;
    @FXML private Label saveLocationLabel;
    @FXML private Button deleteSaveButton;
    @FXML private Button clearScoresButton;

    private AppContext context;

    private final SaveGameService saveService = new SaveGameService();
    private final HighScoreService scoreService = new HighScoreService();

    //SETUP

    @FXML
    private void initialize() {
        // Both combo boxes are filled from enums, so neither needs the context.
        difficultyCombo.setItems(FXCollections.observableArrayList(Difficulty.values()));
        speedCombo.setItems(FXCollections.observableArrayList(ClockSpeed.values()));

        difficultyCombo.valueProperty().addListener(
                (observable, oldValue, newValue) -> showDifficultyDetails(newValue));
    }

    /**
     * Shows the current preferences and the saved-data status
     *
     * @param context the shared application state
     */
    @Override
    public void init(AppContext context) {
        this.context = context;

        difficultyCombo.setValue(context.getSelectedDifficulty());
        speedCombo.setValue(ClockSpeed.fromMultiplier(context.getClockSpeed()));
        eventsCheckBox.setSelected(context.isEventsEnabled());
        lightThemeCheckBox.setSelected(context.isLightTheme());

        // Listeners are attached AFTER the initial values are set, so restoring
        // the saved settings does not itself count as the player changing them.
        speedCombo.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                context.setClockSpeed(newValue.getMultiplier());
            }
        });

        eventsCheckBox.selectedProperty().addListener(
                (observable, oldValue, newValue) -> context.setEventsEnabled(newValue));

        lightThemeCheckBox.selectedProperty().addListener((observable, oldValue, newValue) -> {
            context.setLightTheme(newValue);
            context.getSceneManager().applyTheme(newValue);
        });

        refreshSavedDataStatus();
    }

    private void showDifficultyDetails(Difficulty difficulty) {
        if (difficulty == null) {
            return;
        }

        difficultyDescription.setText(difficulty.getDescription());
        difficultyTargets.setText(String.format("%s  →  %s     %s in %d days     volatility x%.2f",
                Formatters.wholeMoney(difficulty.getStartingCash()),
                Formatters.wholeMoney(difficulty.getTargetValue()),
                Formatters.percent(difficulty.getRequiredGainPercent()),
                difficulty.getTotalDays(),
                difficulty.getVolatilityMultiplier()));

        if (context != null) {
            context.setSelectedDifficulty(difficulty);
        }
    }

    /** Updates the saved-data section and enables or disables its buttons. */
    private void refreshSavedDataStatus() {
        boolean hasSave = saveService.saveExists();
        int scoreCount = scoreService.load().size();

        saveStatusLabel.setText(String.format("%s   ·   %d recorded %s",
                hasSave ? "A saved game exists." : "No saved game.",
                scoreCount,
                scoreCount == 1 ? "run" : "runs"));

        deleteSaveButton.setDisable(!hasSave);
        clearScoresButton.setDisable(scoreCount == 0);

        saveLocationLabel.setText(SaveGameService.defaultSaveDirectory().toString());
    }

    //ACTIONS

    /** Both destructive actions confirm first. See the note in Dialogs. */
    @FXML
    private void onDeleteSave() {
        if (!Dialogs.confirm(window(), "Delete saved game?",
                "The game in progress will be gone permanently.",
                "Delete it", "Keep it")) {
            return;
        }

        try {
            saveService.delete();
        } catch (java.io.IOException e) {
            Dialogs.error(window(), "Could not delete",
                    "The save file could not be deleted: " + e.getMessage());
        }
        refreshSavedDataStatus();
    }

    @FXML
    private void onClearScores() {
        if (!Dialogs.confirm(window(), "Clear high scores?",
                "Every recorded run will be deleted permanently.",
                "Delete them", "Keep them")) {
            return;
        }

        scoreService.clear();
        refreshSavedDataStatus();
    }

    @FXML
    private void onBack() {
        context.getSceneManager().goBack(ScreenId.MAIN_MENU);
    }

    private javafx.stage.Window window() {
        return difficultyCombo.getScene() == null ? null : difficultyCombo.getScene().getWindow();
    }
}
