package org.mossimo.finalprojectsem3final.controller;

import org.mossimo.finalprojectsem3final.app.AppContext;
import org.mossimo.finalprojectsem3final.app.SceneManager;
import org.mossimo.finalprojectsem3final.app.ScreenId;
import org.mossimo.finalprojectsem3final.model.Game;
import org.mossimo.finalprojectsem3final.model.Portfolio;
import org.mossimo.finalprojectsem3final.model.Simulation;
import org.mossimo.finalprojectsem3final.util.Formatters;
import org.mossimo.finalprojectsem3final.util.StatisticsCalculator;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.util.List;

public class ResultsController implements SceneManager.ScreenController {
    @FXML private Label verdictLabel;
    @FXML private Label verdictSubtitle;
    @FXML private GridPane resultsGrid;
    @FXML private Label marketComparisonLabel;
    @FXML private VBox highlightsBox;
    @FXML private Label seedLabel;

    private AppContext context;
    private Game game;

    @Override
    public void init(AppContext context) {
        this.context = context;
        this.game = context.requireGame();

        showVerdict();
        buildResultsGrid();

        seedLabel.setText("Seed " + game.getConfig().getSeed()
                + "   ·   " + game.getConfig().getDifficulty().getDisplayName());
    }

    private void showVerdict() {
        Simulation simulation = game.getSimulation();
        Portfolio portfolio = game.getPortfolio();

        double profit = portfolio.getProfitLoss();

        verdictLabel.getStyleClass().removeAll("gain", "loss", "warning");

        if (simulation.hasWon()) {
            verdictLabel.setText("TARGET REACHED");
            verdictLabel.getStyleClass().add("gain");
            verdictSubtitle.setText(String.format(
                    "You turned %s into %s in %d trading days.",
                    Formatters.money(portfolio.getStartingCash()),
                    Formatters.money(portfolio.getTotalValue()),
                    game.getConfig().getTotalDays()));
        } else if (profit > 0) {
            verdictLabel.setText("CLOSE");
            verdictLabel.getStyleClass().add("warning");
            verdictSubtitle.setText(String.format(
                    "You made %s, but finished %s short of the %s target.",
                    Formatters.money(profit),
                    Formatters.money(simulation.getAmountToTarget()),
                    Formatters.money(simulation.getTargetValue())));
        } else {
            verdictLabel.setText("TARGET MISSED");
            verdictLabel.getStyleClass().add("loss");
            verdictSubtitle.setText(String.format(
                    "You finished with %s, down %s from where you started.",
                    Formatters.money(portfolio.getTotalValue()),
                    Formatters.money(Math.abs(profit))));
        }
    }

    private void buildResultsGrid() {
        resultsGrid.getChildren().clear();

        Portfolio portfolio = game.getPortfolio();
        Simulation simulation = game.getSimulation();

        int row = 0;
        addRow(row++, "Starting money", Formatters.money(portfolio.getStartingCash()), null);
        addRow(row++, "Final value", Formatters.money(portfolio.getTotalValue()), null);

        double profit = portfolio.getProfitLoss();
        addRow(row++, "Profit / loss", Formatters.signedMoney(profit),
                Formatters.signClass(profit));
        addRow(row++, "Return", Formatters.percent(portfolio.getReturnPercent()),
                Formatters.signClass(profit));

        addRow(row++, "Target", Formatters.money(simulation.getTargetValue()), null);
        addRow(row++, "Peak value", Formatters.money(simulation.getPeakValue()), null);

        addRow(row++, "Trades made", String.valueOf(portfolio.getTradeCount()), null);

        double realised = portfolio.getRealisedProfit();
        addRow(row++, "Realised profit", Formatters.signedMoney(realised),
                Formatters.signClass(realised));

        List<Double> dailyValues = simulation.getDailyValueHistory();
        double drawdown = StatisticsCalculator.maxDrawdownPercent(dailyValues);
        addRow(row++, "Worst drawdown", Formatters.plainPercent(drawdown),
                drawdown > 20 ? "loss" : null);

        addRow(row, "News events", String.valueOf(game.getEventGenerator().getEventCount()), null);
    }

    private void addRow(int row, String caption, String value, String styleClass) {
        Label captionLabel = new Label(caption);
        captionLabel.getStyleClass().add("result-row-label");

        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("result-row-value");
        if (styleClass != null) {
            valueLabel.getStyleClass().add(styleClass);
        }

        resultsGrid.add(captionLabel, 0, row);
        resultsGrid.add(valueLabel, 1, row);
    }

    @FXML
    private void onPlayAgain() {
        context.setCurrentGame(game.restart());
        context.show(ScreenId.DASHBOARD);
    }

    @FXML
    private void onPortfolio() {
        context.show(ScreenId.PORTFOLIO);
    }

    @FXML
    private void onHighScores() {
    }

    @FXML
    private void onMenu() {
        context.show(ScreenId.MAIN_MENU);
    }
}
