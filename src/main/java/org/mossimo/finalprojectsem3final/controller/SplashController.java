package org.mossimo.finalprojectsem3final.controller;

import org.mossimo.finalprojectsem3final.app.AppContext;
import org.mossimo.finalprojectsem3final.app.SceneManager;
import org.mossimo.finalprojectsem3final.app.ScreenId;
import org.mossimo.finalprojectsem3final.ui.SoundPlayer;
import org.mossimo.finalprojectsem3final.model.Difficulty;
import org.mossimo.finalprojectsem3final.model.Game;
import org.mossimo.finalprojectsem3final.model.Stock;
import org.mossimo.finalprojectsem3final.util.PriceGenerator;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.stage.Window;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller for the loading screen shown at start-up
 *
 * <p>Draws a generated market line across the background while a short list of
 * warm-up steps runs (building the model, generating prices, loading company
 * data, preparing charts), then fades into the main menu. The warm-up makes
 * the first real screen open without a pause
 */
public class SplashController implements SceneManager.ScreenController {
    private static final Duration LINE_DURATION = Duration.seconds(3.4);

    private static final Duration TITLE_DURATION = Duration.millis(900);

    private static final Duration FADE_DURATION = Duration.millis(520);

    private static final int BACKDROP_TICKS = 150;

    private static final Color LINE = Color.web("#58a6ff");

    @FXML private StackPane root;
    @FXML private Canvas backdrop;
    @FXML private VBox contentBox;
    @FXML private Label titleLabel;
    @FXML private Label subtitleLabel;
    @FXML private ProgressBar progressBar;
    @FXML private Label statusLabel;

    private AppContext context;

    private final List<Double> series = new ArrayList<>();

    private final SimpleDoubleProperty drawn = new SimpleDoubleProperty(0);

    private final List<Step> steps = List.of(
            new Step("Building the market model", this::warmUpModel),
            new Step("Generating price histories", this::generateBackdropSeries),
            new Step("Loading company data", this::warmUpCompanies),
            new Step("Preparing charts", this::warmUpInterface),
            new Step("Opening the exchange", () -> { }));

    @FXML
    private void initialize() {
        SoundPlayer.playMusic();

        backdrop.widthProperty().bind(root.widthProperty());
        backdrop.heightProperty().bind(root.heightProperty());

        backdrop.widthProperty().addListener((obs, old, now) -> drawLine());
        backdrop.heightProperty().addListener((obs, old, now) -> drawLine());

        drawn.addListener((obs, old, now) -> drawLine());

        contentBox.setOpacity(0);
        titleLabel.setScaleX(0.86);
        titleLabel.setScaleY(0.86);
        statusLabel.setText("");
    }

    /**
     * Generates the background line and starts the sequence once the window is
     * showing
     *
     * @param context the shared application state
     */
    @Override
    public void init(AppContext context) {
        this.context = context;

        generateBackdropSeries();

        waitForWindow(this::runSequence);
    }

    private void waitForWindow(Runnable action) {
        Window window = root.getScene() == null ? null : root.getScene().getWindow();

        if (window != null && window.isShowing()) {
            action.run();
            return;
        }

        root.sceneProperty().addListener((sceneObs, oldScene, newScene) -> {
            if (newScene == null) {
                return;
            }
            newScene.windowProperty().addListener((windowObs, oldWindow, newWindow) -> {
                if (newWindow != null) {
                    newWindow.showingProperty().addListener((showObs, wasShowing, isShowing) -> {
                        if (isShowing) {
                            action.run();
                        }
                    });
                }
            });
        });

        if (root.getScene() != null && root.getScene().getWindow() != null) {
            root.getScene().getWindow().showingProperty()
                    .addListener((obs, wasShowing, isShowing) -> {
                        if (isShowing) {
                            action.run();
                        }
                    });
        }
    }

    private void runSequence() {
        playEntrance();
        sweepTheLine();
        runSteps();
    }

    private void playEntrance() {
        FadeTransition fade = new FadeTransition(TITLE_DURATION, contentBox);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.setInterpolator(Interpolator.EASE_OUT);

        ScaleTransition scale = new ScaleTransition(TITLE_DURATION, titleLabel);
        scale.setFromX(0.86);
        scale.setFromY(0.86);
        scale.setToX(1.0);
        scale.setToY(1.0);
        scale.setInterpolator(Interpolator.EASE_OUT);

        fade.play();
        scale.play();
    }

    private void sweepTheLine() {
        Timeline sweep = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(drawn, 0.0)),
                new KeyFrame(LINE_DURATION,
                        new KeyValue(drawn, 1.0, Interpolator.EASE_BOTH)));
        sweep.play();
    }

    private void runSteps() {
        Timeline timeline = new Timeline();

        Duration perStep = LINE_DURATION.divide(steps.size());

        for (int i = 0; i < steps.size(); i++) {
            Step step = steps.get(i);
            int stepNumber = i + 1;

            timeline.getKeyFrames().add(new KeyFrame(
                    perStep.multiply(stepNumber),
                    event -> {
                        statusLabel.setText(step.caption());
                        step.work().run();
                    },

                    new KeyValue(progressBar.progressProperty(),
                            (double) stepNumber / steps.size(),
                            Interpolator.EASE_BOTH)));
        }

        timeline.setOnFinished(event -> fadeToMenu());
        timeline.play();
    }

    private void fadeToMenu() {
        FadeTransition fade = new FadeTransition(FADE_DURATION, root);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        fade.setInterpolator(Interpolator.EASE_IN);

        fade.setOnFinished(event -> context.show(ScreenId.MAIN_MENU));
        fade.play();
    }

    private void drawLine() {
        double width = backdrop.getWidth();
        double height = backdrop.getHeight();

        GraphicsContext gc = backdrop.getGraphicsContext2D();
        gc.clearRect(0, 0, width, height);

        if (width < 8 || height < 8 || series.size() < 2) {
            return;
        }

        double min = series.stream().mapToDouble(Double::doubleValue).min().orElse(0);
        double max = series.stream().mapToDouble(Double::doubleValue).max().orElse(1);
        double range = (max - min) <= 0 ? 1 : (max - min);

        double top = height * 0.52;
        double usableHeight = height * 0.34;

        int pointsToDraw = Math.max(2, (int) (series.size() * drawn.get()));

        double[] xs = new double[pointsToDraw];
        double[] ys = new double[pointsToDraw];

        for (int i = 0; i < pointsToDraw; i++) {
            xs[i] = (double) i / (series.size() - 1) * width;
            ys[i] = top + (1 - (series.get(i) - min) / range) * usableHeight;
        }

        gc.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, LINE.deriveColor(0, 1, 1, 0.16)),
                new Stop(1, LINE.deriveColor(0, 1, 1, 0.0))));

        gc.beginPath();
        gc.moveTo(xs[0], height);
        for (int i = 0; i < pointsToDraw; i++) {
            gc.lineTo(xs[i], ys[i]);
        }
        gc.lineTo(xs[pointsToDraw - 1], height);
        gc.closePath();
        gc.fill();

        gc.setStroke(LINE.deriveColor(0, 1, 1, 0.75));
        gc.setLineWidth(2);
        gc.beginPath();
        gc.moveTo(xs[0], ys[0]);
        for (int i = 1; i < pointsToDraw; i++) {
            gc.lineTo(xs[i], ys[i]);
        }
        gc.stroke();

        double headX = xs[pointsToDraw - 1];
        double headY = ys[pointsToDraw - 1];

        gc.setFill(LINE.deriveColor(0, 1, 1, 0.22));
        gc.fillOval(headX - 9, headY - 9, 18, 18);
        gc.setFill(LINE);
        gc.fillOval(headX - 3, headY - 3, 6, 6);
    }

    private void warmUpModel() {
        Game throwaway = Game.seededNoEvents(Difficulty.NORMAL, 1L);
        throwaway.getSimulation().start();

        for (int i = 0; i < 24; i++) {
            throwaway.getSimulation().tick();
        }
    }

    private void generateBackdropSeries() {
        if (!series.isEmpty()) {
            return;
        }

        PriceGenerator generator = new PriceGenerator(7L);
        Stock showcase = new Stock("SPL", "Splash", "Display",
                "The line on the loading screen.", 100.00, 0.035, 0.004);

        for (int i = 0; i < BACKDROP_TICKS; i++) {
            generator.tick(showcase);
        }

        series.addAll(showcase.getPriceHistory());
    }

    private void warmUpCompanies() {
        org.mossimo.finalprojectsem3final.model.Market.createDefaultMarket(new PriceGenerator(2L));
    }

    private void warmUpInterface() {
        Class<?>[] warmed = {
                org.mossimo.finalprojectsem3final.ui.MiniChartPanel.class,
                org.mossimo.finalprojectsem3final.ui.chart.PriceChartBuilder.class,
                org.mossimo.finalprojectsem3final.ui.StatisticsPanel.class,
                org.mossimo.finalprojectsem3final.ui.TradePanel.class,
                org.mossimo.finalprojectsem3final.ui.SummaryBar.class,
                org.mossimo.finalprojectsem3final.ui.MarketTableFactory.class,
                org.mossimo.finalprojectsem3final.ui.NewsTicker.class
        };

        for (Class<?> type : warmed) {
            type.getName();
        }
    }

    private record Step(String caption, Runnable work) {
    }
}
