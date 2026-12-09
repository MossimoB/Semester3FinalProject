package org.mossimo.finalprojectsem3final.controller;

import org.mossimo.finalprojectsem3final.app.AppContext;
import org.mossimo.finalprojectsem3final.app.SceneManager;
import org.mossimo.finalprojectsem3final.app.ScreenId;
import org.mossimo.finalprojectsem3final.model.Achievement;
import org.mossimo.finalprojectsem3final.model.Game;
import org.mossimo.finalprojectsem3final.model.HighScore;
import org.mossimo.finalprojectsem3final.model.Portfolio;
import org.mossimo.finalprojectsem3final.model.Simulation;
import org.mossimo.finalprojectsem3final.model.Stock;
import org.mossimo.finalprojectsem3final.model.Transaction;
import org.mossimo.finalprojectsem3final.persistence.HighScoreService;
import org.mossimo.finalprojectsem3final.persistence.SaveGameService;
import org.mossimo.finalprojectsem3final.ui.chart.PortfolioChartBuilder;
import org.mossimo.finalprojectsem3final.ui.SoundPlayer;
import org.mossimo.finalprojectsem3final.util.AchievementChecker;
import org.mossimo.finalprojectsem3final.util.Formatters;
import org.mossimo.finalprojectsem3final.util.HindsightCalculator;
import org.mossimo.finalprojectsem3final.util.StatisticsCalculator;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Controller for the end-of-game screen
 *
 * <p>Shows the verdict, the final numbers, how the player did against the market
 * index, the best and worst trades, a chart of the account value by day and
 * the achievements earned. It also records the high score and deletes the save
 * file, since a finished game cannot be resumed
 */
public class ResultsController implements SceneManager.ScreenController {
    @FXML private Label verdictLabel;
    @FXML private Label verdictSubtitle;
    @FXML private GridPane resultsGrid;
    @FXML private Label marketComparisonLabel;
    @FXML private VBox highlightsBox;
    @FXML private VBox hindsightBox;
    @FXML private Label seedLabel;

    @FXML private javafx.scene.layout.StackPane chartContainer;
    @FXML private javafx.scene.layout.FlowPane achievementsPane;

    private AppContext context;
    private Game game;

    private final HighScoreService scoreService = new HighScoreService();
    private final SaveGameService saveService = new SaveGameService();

    private final PortfolioChartBuilder portfolioChart = new PortfolioChartBuilder();

    /**
     * Builds every section of the results from the finished game
     *
     * @param context the shared application state, which must hold a finished game
     */
    @Override
    public void init(AppContext context) {
        this.context = context;
        this.game = context.requireGame();

        SoundPlayer.playGameOver(game.getSimulation().hasWon());

        showVerdict();
        buildResultsGrid();
        showMarketComparison();
        buildHighlights();
        buildHindsight();

        seedLabel.setText("Seed " + game.getConfig().getSeed()
                + "   ·   " + game.getConfig().getDifficulty().getDisplayName());

        recordScore();

        chartContainer.getChildren().add(portfolioChart.getChart());
        portfolioChart.show(game.getSimulation());
        showAchievements();
    }

    private void showAchievements() {
        achievementsPane.getChildren().clear();

        Set<Achievement> earned = AchievementChecker.check(game);

        if (earned.isEmpty()) {
            Label none = new Label("No achievements this run. Try holding four "
                    + "companies at once, or buying one while it is down 20%.");
            none.getStyleClass().add("muted-text");
            none.setWrapText(true);
            achievementsPane.getChildren().add(none);
            return;
        }

        for (Achievement achievement : earned) {
            Label name = new Label(achievement.getDisplayName());
            name.getStyleClass().add("achievement-name");

            Label description = new Label(achievement.getDescription());
            description.getStyleClass().add("muted-text");
            description.setWrapText(true);
            description.setMaxWidth(250);

            VBox badge = new VBox(2, name, description);
            badge.getStyleClass().addAll("achievement", "achievement-earned");

            if (achievement.isUnflattering()) {
                badge.setStyle("-fx-border-color: -ink-loss;");
            }

            achievementsPane.getChildren().add(badge);
        }
    }

    private void recordScore() {
        int position = scoreService.record(HighScore.from(game));

        if (position == 1) {
            addHighlight("New personal best. This is your top run.", "gain");
        } else if (position > 0) {
            addHighlight("Recorded at position " + position
                    + " in the high score table.", "muted-text");
        }

        try {
            saveService.delete();
        } catch (java.io.IOException e) {
        }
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

    private void showMarketComparison() {
        double playerReturn = game.getPortfolio().getReturnPercent();
        double marketReturn = game.getMarket().getMarketIndex();
        double difference = playerReturn - marketReturn;

        marketComparisonLabel.getStyleClass().removeAll("gain", "loss");

        if (difference > 0) {
            marketComparisonLabel.getStyleClass().add("gain");
            marketComparisonLabel.setText(String.format(
                    "You returned %s against a market that moved %s. "
                            + "You beat the market by %.2f points.",
                    Formatters.percent(playerReturn),
                    Formatters.percent(marketReturn),
                    difference));
        } else {
            marketComparisonLabel.getStyleClass().add("loss");
            marketComparisonLabel.setText(String.format(
                    "You returned %s against a market that moved %s. "
                            + "Buying every company on day one and doing nothing "
                            + "would have beaten you by %.2f points.",
                    Formatters.percent(playerReturn),
                    Formatters.percent(marketReturn),
                    Math.abs(difference)));
        }
    }

    private void buildHighlights() {
        highlightsBox.getChildren().clear();

        List<Transaction> sales = game.getPortfolio().getTransactions().stream()
                .filter(transaction -> !transaction.isBuy())
                .toList();

        if (!sales.isEmpty()) {
            Transaction best = sales.stream()
                    .max(Comparator.comparingDouble(Transaction::getRealisedProfit))
                    .orElseThrow();
            Transaction worst = sales.stream()
                    .min(Comparator.comparingDouble(Transaction::getRealisedProfit))
                    .orElseThrow();

            addHighlight(String.format("Best sale: %d %s on day %d, for %s",
                    best.getShares(), best.getSymbol(), best.getSimulationDay(),
                    Formatters.signedMoney(best.getRealisedProfit())),
                    best.getRealisedProfit() >= 0 ? "gain" : "loss");

            if (worst != best) {
                addHighlight(String.format("Worst sale: %d %s on day %d, for %s",
                        worst.getShares(), worst.getSymbol(), worst.getSimulationDay(),
                        Formatters.signedMoney(worst.getRealisedProfit())),
                        worst.getRealisedProfit() >= 0 ? "gain" : "loss");
            }
        }

        Stock worst = game.getMarket().getWorstPerformer().orElse(null);
        if (worst != null) {
            addHighlight(String.format("Worst company of the run: %s at %s.",
                    worst.getCompanyName(),
                    Formatters.percent(worst.getTotalPercentChange())),
                    "muted-text");
        }
    }

    private void buildHindsight() {
        hindsightBox.getChildren().clear();

        Stock best = HindsightCalculator.bestStock(game.getMarket());

        for (Map.Entry<String, Double> entry
                : HindsightCalculator.buyAndHoldReturns(game.getMarket()).entrySet()) {
            Label label = new Label(String.format("%s   %s",
                    entry.getKey(), Formatters.percent(entry.getValue())));
            label.getStyleClass().addAll("body-text", "mono",
                    entry.getValue() >= 0 ? "gain" : "loss");
            if (best != null && best.getSymbol().equals(entry.getKey())) {
                label.setStyle("-fx-font-weight: bold;");
                label.setText(label.getText() + "   best stock");
            }
            hindsightBox.getChildren().add(label);
        }
    }

    private void addHighlight(String text, String styleClass) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.getStyleClass().add("body-text");
        if (styleClass != null) {
            label.getStyleClass().add(styleClass);
        }
        highlightsBox.getChildren().add(label);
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
        context.show(ScreenId.HIGH_SCORES);
    }

    @FXML
    private void onMenu() {
        context.show(ScreenId.MAIN_MENU);
    }
}
