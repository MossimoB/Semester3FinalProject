package org.mossimo.finalprojectsem3final.controller;

import org.mossimo.finalprojectsem3final.app.AppContext;
import org.mossimo.finalprojectsem3final.app.SceneManager;
import org.mossimo.finalprojectsem3final.app.ScreenId;
import org.mossimo.finalprojectsem3final.model.HighScore;
import org.mossimo.finalprojectsem3final.persistence.HighScoreService;
import org.mossimo.finalprojectsem3final.ui.Dialogs;
import org.mossimo.finalprojectsem3final.ui.cell.MoneyTableCell;
import org.mossimo.finalprojectsem3final.ui.cell.PercentTableCell;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.List;
import java.util.function.Function;

/**
 * the high score screen
 */
public class HighScoreController implements SceneManager.ScreenController {
    private static final String RIGHT = "-fx-alignment: CENTER-RIGHT;";

    @FXML private Label subtitleLabel;
    @FXML private Button clearButton;
    @FXML private TableView<HighScore> scoresTable;

    private AppContext context;
    private final HighScoreService service = new HighScoreService();
    private final ObservableList<HighScore> rows = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        buildColumns();
        scoresTable.setItems(rows);
        scoresTable.setPlaceholder(new Label("No games finished yet. Play one to the end."));
    }

    @Override
    public void init(AppContext context) {
        this.context = context;
        reload();
    }

    private void reload() {
        List<HighScore> scores = service.load();
        rows.setAll(scores);

        subtitleLabel.setText(scores.isEmpty()
                ? ""
                : scores.size() + (scores.size() == 1 ? " run" : " runs"));

        clearButton.setDisable(scores.isEmpty());
    }

    /* =========================================================================
     * COLUMNS
     * ====================================================================== */

    private void buildColumns() {
        scoresTable.getColumns().clear();

        // Rank. Derived from the row's position, so it always matches the sort
        // order rather than being stored on the HighScore itself.
        TableColumn<HighScore, String> rank = new TableColumn<>("#");
        rank.setPrefWidth(46);
        rank.setStyle(RIGHT);
        rank.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String ignored, boolean empty) {
                super.updateItem(ignored, empty);
                setText(empty ? null : String.valueOf(getIndex() + 1));
                getStyleClass().add("mono");
            }
        });
        scoresTable.getColumns().add(rank);

        scoresTable.getColumns().add(text("Played", 132, HighScore::getPlayedAt));
        scoresTable.getColumns().add(text("Difficulty", 92, HighScore::getDifficultyDisplayName));

        // Result. A win reads green, a loss red.
        TableColumn<HighScore, String> result = new TableColumn<>("Result");
        result.setPrefWidth(78);
        result.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().isWon() ? "WON" : "lost"));
        result.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                getStyleClass().removeAll("gain", "loss");
                if (empty || value == null) {
                    setText(null);
                    return;
                }
                setText(value);
                getStyleClass().add("WON".equals(value) ? "gain" : "loss");
            }
        });
        scoresTable.getColumns().add(result);

        scoresTable.getColumns().add(money("Final value", 124, HighScore::getFinalValue, false));
        scoresTable.getColumns().add(percent("Return", 96, HighScore::getReturnPercent));
        scoresTable.getColumns().add(percent("Market", 96, HighScore::getMarketReturnPercent));

        // Alpha: the column the table is actually sorted by.
        TableColumn<HighScore, Double> alpha = percent("vs market", 108, HighScore::getAlpha);
        scoresTable.getColumns().add(alpha);

        TableColumn<HighScore, String> trades = text("Trades", 76,
                score -> String.valueOf(score.getTradeCount()));
        trades.setStyle(RIGHT);
        scoresTable.getColumns().add(trades);

        TableColumn<HighScore, String> seed = text("Seed", 132,
                score -> String.valueOf(score.getSeed()));
        seed.setStyle(RIGHT);
        scoresTable.getColumns().add(seed);

        // Sorting is left ON here, unlike the market table. This data is static,
        // so a player re-sorting it is genuinely useful rather than a moving
        // target. The default order comes from HighScoreService.
        scoresTable.getColumns().forEach(column -> column.setSortable(true));
        rank.setSortable(false);
    }

    private TableColumn<HighScore, String> text(String title, int width,
                                                Function<HighScore, String> getter) {
        TableColumn<HighScore, String> column = new TableColumn<>(title);
        column.setPrefWidth(width);
        column.setCellValueFactory(cell -> new SimpleStringProperty(getter.apply(cell.getValue())));
        column.setCellFactory(unused -> {
            TableCell<HighScore, String> cell = new TableCell<>() {
                @Override
                protected void updateItem(String value, boolean empty) {
                    super.updateItem(value, empty);
                    setText(empty ? null : value);
                }
            };
            cell.getStyleClass().add("mono");
            return cell;
        });
        return column;
    }

    private TableColumn<HighScore, Double> money(String title, int width,
                                                 Function<HighScore, Double> getter,
                                                 boolean coloured) {
        TableColumn<HighScore, Double> column = new TableColumn<>(title);
        column.setPrefWidth(width);
        column.setStyle(RIGHT);
        column.setCellValueFactory(cell -> new SimpleObjectProperty<>(getter.apply(cell.getValue())));
        column.setCellFactory(unused -> new MoneyTableCell<>(coloured));
        return column;
    }

    private TableColumn<HighScore, Double> percent(String title, int width,
                                                   Function<HighScore, Double> getter) {
        TableColumn<HighScore, Double> column = new TableColumn<>(title);
        column.setPrefWidth(width);
        column.setStyle(RIGHT);
        column.setCellValueFactory(cell -> new SimpleObjectProperty<>(getter.apply(cell.getValue())));
        column.setCellFactory(unused -> new PercentTableCell<>(false));
        return column;
    }

    /* =========================================================================
     * ACTIONS
     * ====================================================================== */

    /**
     * Wipes the table.
     *
     * <p>Confirmed first, because it is destructive and cannot be undone. This
     * is the "the player must decide something" case from {@link Dialogs}.</p>
     */
    @FXML
    private void onClear() {
        boolean confirmed = Dialogs.confirm(
                scoresTable.getScene() == null ? null : scoresTable.getScene().getWindow(),
                "Clear high scores?",
                "This deletes every recorded run permanently. It cannot be undone.",
                "Delete them", "Keep them");

        if (confirmed) {
            service.clear();
            reload();
        }
    }

    /**
     * Goes back to whichever screen the player arrived from.
     *
     * <p>This screen is reachable from both the main menu and the results
     * screen. A hard-coded destination strands whoever came the other way, and
     * guessing from {@code hasGame()} gets it wrong for a player who finished a
     * game and then went to the menu. SceneManager remembers one step of
     * history, which is all this application needs.</p>
     */
    @FXML
    private void onBack() {
        context.getSceneManager().goBack(ScreenId.MAIN_MENU);
    }
}
