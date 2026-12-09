package org.mossimo.finalprojectsem3final.controller;

import org.mossimo.finalprojectsem3final.app.AppContext;
import org.mossimo.finalprojectsem3final.app.KeyboardShortcuts;
import org.mossimo.finalprojectsem3final.app.SceneManager;
import org.mossimo.finalprojectsem3final.app.ScreenId;
import org.mossimo.finalprojectsem3final.model.Game;
import org.mossimo.finalprojectsem3final.model.PendingOrder;
import org.mossimo.finalprojectsem3final.model.Simulation;
import org.mossimo.finalprojectsem3final.model.Stock;
import org.mossimo.finalprojectsem3final.model.TradeResult;
import org.mossimo.finalprojectsem3final.ui.ClockSpeed;
import org.mossimo.finalprojectsem3final.ui.SoundPlayer;
import org.mossimo.finalprojectsem3final.ui.MarketTableFactory;
import org.mossimo.finalprojectsem3final.ui.MiniChartPanel;
import org.mossimo.finalprojectsem3final.ui.SimulationClock;
import org.mossimo.finalprojectsem3final.persistence.SaveGameService;
import org.mossimo.finalprojectsem3final.ui.Dialogs;
import org.mossimo.finalprojectsem3final.ui.NewsTicker;
import org.mossimo.finalprojectsem3final.ui.StatisticsPanel;
import org.mossimo.finalprojectsem3final.ui.TradePanel;
import org.mossimo.finalprojectsem3final.ui.chart.PriceChartBuilder;
import org.mossimo.finalprojectsem3final.ui.SummaryBar;
import org.mossimo.finalprojectsem3final.util.Formatters;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableView;
import javafx.scene.layout.StackPane;

/**
 * Controller for the main trading screen
 *
 * <p>Connects the game to everything the player sees: the clock and speed
 * buttons, the summary bar, the market table, the six mini charts, the large
 * price chart and statistics for the selected company, the trade panel and the
 * news ticker. A {@link SimulationClock} calls {@link #refresh()} after every
 * simulated hour
 */
public class DashboardController implements SceneManager.ScreenController {
    @FXML private Label difficultyLabel;
    @FXML private Label clockLabel;
    @FXML private Label stateLabel;
    @FXML private ProgressBar progressBar;

    @FXML private Button playPauseButton;
    @FXML private Button speedButton;

    @FXML private SummaryBar summaryBar;
    @FXML private TableView<Stock> marketTable;
    @FXML private Label marketIndexLabel;
    @FXML private MiniChartPanel miniCharts;

    @FXML private Label detailNameLabel;
    @FXML private Label riskBadge;
    @FXML private Label detailIndustryLabel;
    @FXML private Label detailPriceLabel;
    @FXML private Label detailChangeLabel;
    @FXML private Label detailDescriptionLabel;

    @FXML private StackPane chartContainer;
    @FXML private StatisticsPanel statisticsPanel;

    @FXML private TradePanel tradePanel;

    @FXML private NewsTicker newsTicker;

    private AppContext context;
    private Game game;
    private Simulation simulation;

    private SimulationClock clock;

    private final PriceChartBuilder priceChart = new PriceChartBuilder();

    private final SaveGameService saveService = new SaveGameService();

    private final ObservableList<Stock> marketRows = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        MarketTableFactory.configure(marketTable, () -> game == null ? null : game.getPortfolio());

        marketTable.setItems(marketRows);

        marketTable.getSelectionModel().selectedItemProperty()
                .addListener((observable, oldStock, newStock) -> showSelectedStock(newStock));

        chartContainer.getChildren().add(priceChart.getChart());

        miniCharts.setOnSelect(stock -> marketTable.getSelectionModel().select(stock));

        tradePanel.setOnBuy(this::buy);
        tradePanel.setOnSell(this::sell);
        tradePanel.setOnStopLoss((price, quantity) -> placeOrder(PendingOrder.Type.STOP_LOSS, price, quantity));
        tradePanel.setOnLimitBuy((price, quantity) -> placeOrder(PendingOrder.Type.LIMIT_BUY, price, quantity));
        tradePanel.setOnCancelOrder(order -> {
            simulation.getOrderBook().cancel(order);
            refresh();
        });
    }

    /**
     * Fills the screen from the current game, creates the clock and registers the
     * Space, S and Ctrl+S shortcuts for this screen
     *
     * @param context the shared application state, which must hold a game
     */
    @Override
    public void init(AppContext context) {
        SoundPlayer.stopMusic();

        this.context = context;
        this.game = context.requireGame();
        this.simulation = game.getSimulation();

        difficultyLabel.setText(game.getConfig().getDifficulty().getDisplayName());

        marketRows.setAll(game.getMarket().getStocks());

        miniCharts.build(game.getMarket().getStocks());

        marketTable.getSelectionModel().selectFirst();

        clock = new SimulationClock(simulation);

        clock.setOnTick(this::refresh);

        clock.setOnFinished(this::onGameFinished);

        KeyboardShortcuts.register(KeyboardShortcuts.ScreenAction.PLAY_PAUSE, this::onPlayPause);
        KeyboardShortcuts.register(KeyboardShortcuts.ScreenAction.SPEED, this::onSpeed);
        KeyboardShortcuts.register(KeyboardShortcuts.ScreenAction.SAVE, this::onSave);

        clock.setSpeed(ClockSpeed.fromMultiplier(context.getClockSpeed()));
        speedButton.setText(clock.getSpeed().getLabel());

        refresh();
    }

    /** Redraws everything that changes when time passes or a trade is made */
    public void refresh() {
        clockLabel.setText(simulation.getClockLabel());
        stateLabel.setText(simulation.getStateLabel());
        progressBar.setProgress(simulation.getProgress());

        summaryBar.update(simulation);

        marketIndexLabel.setText("Market index " +
                Formatters.percent(game.getMarket().getMarketIndex()));

        newsTicker.show(simulation.getLastEvent());

        marketTable.refresh();

        miniCharts.update(marketTable.getSelectionModel().getSelectedItem());

        showSelectedStock(marketTable.getSelectionModel().getSelectedItem());

        tradePanel.setOrders(simulation.getOrderBook().getOrders());
    }

    private void showSelectedStock(Stock stock) {
        if (stock == null) {
            detailNameLabel.setText("Select a company");
            detailIndustryLabel.setText("");
            detailPriceLabel.setText("—");
            detailChangeLabel.setText("");
            detailDescriptionLabel.setText("");
            riskBadge.setText("");
            priceChart.clear();
            statisticsPanel.update(null);
            tradePanel.update(null, null);
            miniCharts.update(null);
            return;
        }

        detailNameLabel.setText(stock.getCompanyName());
        detailIndustryLabel.setText(stock.getIndustry() + " · " + stock.getSymbol());
        detailPriceLabel.setText(Formatters.money(stock.getCurrentPrice()));
        detailDescriptionLabel.setText(stock.getDescription());

        detailChangeLabel.setText(String.format("%s today     %s overall",
                Formatters.percent(stock.getPercentChange()),
                Formatters.percent(stock.getTotalPercentChange())));

        detailChangeLabel.getStyleClass().removeAll("gain", "loss", "neutral");
        detailChangeLabel.getStyleClass().add(Formatters.signClass(stock.getPercentChange()));

        priceChart.show(stock);
        statisticsPanel.update(stock);
        tradePanel.update(stock, game.getPortfolio());

        miniCharts.update(stock);

        riskBadge.setText(stock.getRiskLabel() + " risk");
        riskBadge.getStyleClass().removeAll("gain", "loss", "warning", "neutral");
        riskBadge.getStyleClass().add(riskColourClass(stock.getRiskLabel()));
    }

    private String riskColourClass(String riskLabel) {
        return switch (riskLabel) {
            case "Low" -> "gain";
            case "Medium" -> "neutral";
            case "High" -> "warning";
            default -> "loss";
        };
    }

    private void placeOrder(PendingOrder.Type type, double price, int quantity) {
        Stock stock = getSelectedStock();
        if (stock == null) {
            return;
        }

        simulation.getOrderBook().add(new PendingOrder(stock.getSymbol(), type, price, quantity));
        tradePanel.showResult(TradeResult.success(null,
                String.format("%s order placed for %d %s at $%,.2f.",
                        type.getLabel(), quantity, stock.getSymbol(), price)));
        refresh();
    }

    private void buy(int quantity) {
        Stock stock = getSelectedStock();
        if (stock == null) {
            return;
        }

        TradeResult result = game.getPortfolio().buy(stock, quantity,
                simulation.getCurrentDay(), simulation.getCurrentHour());

        tradePanel.showResult(result);
        refresh();
    }

    private void sell(int quantity) {
        Stock stock = getSelectedStock();
        if (stock == null) {
            return;
        }

        var holding = game.getPortfolio().getHolding(stock.getSymbol());

        if (holding != null && holding.getShares() >= quantity && quantity > 0) {
            double lossPerShare = holding.getAverageCost() - stock.getCurrentPrice();

            if (lossPerShare > 0) {
                double totalLoss = lossPerShare * quantity;

                boolean confirmed = Dialogs.confirm(
                        sellConfirmOwner(),
                        "Sell at a loss?",
                        String.format(
                                "You paid an average of %s per share and %s is now %s.%n%n"
                                        + "Selling %d shares locks in a loss of %s.",
                                Formatters.money(holding.getAverageCost()),
                                stock.getSymbol(),
                                Formatters.money(stock.getCurrentPrice()),
                                quantity,
                                Formatters.money(totalLoss)),
                        "Sell anyway", "Keep holding");

                if (!confirmed) {
                    tradePanel.clearMessage();
                    return;
                }
            }
        }

        TradeResult result = game.getPortfolio().sell(stock, quantity,
                simulation.getCurrentDay(), simulation.getCurrentHour());

        tradePanel.showResult(result);
        refresh();
    }

    private javafx.stage.Window dialogOwner() {
        return marketTable.getScene() == null ? null : marketTable.getScene().getWindow();
    }

    private javafx.stage.Window sellConfirmOwner() {
        return marketTable.getScene() == null ? null : marketTable.getScene().getWindow();
    }

    @FXML
    private void onPlayPause() {
        clock.toggle();

        playPauseButton.setText(clock.getPlayPauseLabel());
        refresh();
    }

    @FXML
    private void onSpeed() {
        ClockSpeed speed = clock.cycleSpeed();
        speedButton.setText(speed.getLabel());

        context.setClockSpeed(speed.getMultiplier());
    }

    private void onGameFinished() {
        playPauseButton.setDisable(true);
        speedButton.setDisable(true);
        tradePanel.setTradingEnabled(false);
        refresh();

        newsTicker.stop();
        context.show(ScreenId.RESULTS);
    }

    private void stopClock() {
        if (clock != null) {
            clock.stop();
        }
        if (newsTicker != null) {
            newsTicker.stop();
        }

        KeyboardShortcuts.clearAll();
    }

    @FXML
    private void onPortfolio() {
        stopClock();
        context.show(ScreenId.PORTFOLIO);
    }

    @FXML
    private void onMenu() {
        stopClock();
        context.show(ScreenId.MAIN_MENU);
    }

    @FXML
    private void onSave() {
        clock.pause();
        playPauseButton.setText(clock.getPlayPauseLabel());

        try {
            saveService.save(game);
            tradePanel.showResult(TradeResult.success(null,
                    "Game saved. You can close StockSim and resume from the main menu."));
        } catch (java.io.IOException e) {
            Dialogs.error(dialogOwner(), "Could not save",
                    "Your game could not be written to disk.\n\n" + e.getMessage());
        }
        refresh();
    }

    /** {@return the company selected in the market table, or null} */
    public Stock getSelectedStock() {
        return marketTable.getSelectionModel().getSelectedItem();
    }

    /** {@return the clock that drives this screen} */
    public SimulationClock getClock() {
        return clock;
    }
}
