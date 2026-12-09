package org.mossimo.finalprojectsem3final.ui;

import org.mossimo.finalprojectsem3final.model.Stock;
import org.mossimo.finalprojectsem3final.util.Formatters;

import javafx.geometry.Insets;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.paint.CycleMethod;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * A three-column grid of small price charts, one for every company
 *
 * <p>Each chart is drawn on a {@code Canvas}, coloured green, red or grey by the
 * company's change since the start, and shows the latest price. Clicking a
 * chart selects that company, and the selected company's chart is outlined
 */
public class MiniChartPanel extends GridPane{
    private static final int COLUMNS = 3;

    private static final Color GAIN = Color.web("#3fb950");
    private static final Color LOSS = Color.web("#f85149");
    private static final Color FLAT = Color.web("#8b949e");
    private static final Color GRID = Color.web("#262d38");

    private int rowCount = 1;

    private final List<ChartCell> cells = new ArrayList<>();

    private Consumer<Stock> onSelect = stock -> { };

    /** Creates an empty grid with three equal columns. Call {@link #build} to add charts */
    public MiniChartPanel() {
        setHgap(8);
        setVgap(8);
        setPadding(new Insets(4, 0, 0, 0));
        getStyleClass().add("mini-chart-panel");

        for (int i = 0; i < COLUMNS; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(100.0 / COLUMNS);
            column.setHgrow(Priority.ALWAYS);
            getColumnConstraints().add(column);
        }
    }

    /**
     * Creates one chart cell per company, filling rows left to right
     *
     * @param stocks the companies to chart, in display order
     */
    public void build(List<Stock> stocks) {
        getChildren().clear();

        cells.clear();

        getRowConstraints().clear();

        rowCount = Math.max(1,
                (int) Math.ceil((double) stocks.size() / COLUMNS));

        int rows = rowCount;

        for (int i = 0; i < rows; i++) {
            RowConstraints row = new RowConstraints();
            row.setPercentHeight(100.0 / rows);
            row.setVgrow(Priority.ALWAYS);
            getRowConstraints().add(row);
        }

        for (int i = 0; i < stocks.size(); i++) {
            ChartCell cell = new ChartCell(stocks.get(i));
            cells.add(cell);
            add(cell.root, i % COLUMNS, i / COLUMNS);
        }
    }

    /**
     * Sets what happens when a chart is clicked
     *
     * @param onSelect called with the company when its chart is clicked, or null for nothing
     */
    public void setOnSelect(Consumer<Stock> onSelect) {
        this.onSelect = (onSelect == null) ? stock -> { } : onSelect;
    }

    /**
     * Redraws every chart with the latest prices
     *
     * @param selected the company to outline, or null for none
     */
    public void update(Stock selected) {
        for (ChartCell cell : cells) {
            cell.redraw(selected != null
                    && selected.getSymbol().equals(cell.stock.getSymbol()));
        }
    }

    private final class ChartCell {

        private final Stock stock;
        private final VBox root = new VBox(2);
        private final Canvas canvas = new Canvas(10, 10);
        private final Label priceLabel = new Label();
        private final Label changeLabel = new Label();

        ChartCell(Stock stock) {
            this.stock = stock;

            Label symbolLabel = new Label(stock.getSymbol());
            symbolLabel.getStyleClass().addAll("mini-chart-symbol", "mono");

            priceLabel.getStyleClass().addAll("mini-chart-price", "mono");
            changeLabel.getStyleClass().addAll("mini-chart-change", "mono");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            HBox header = new HBox(6, symbolLabel, spacer, priceLabel);

            root.getChildren().addAll(header, canvas, changeLabel);
            root.getStyleClass().add("mini-chart");

            root.setOnMouseClicked(event -> onSelect.accept(stock));

            canvas.widthProperty().bind(
                    MiniChartPanel.this.widthProperty()
                            .divide(COLUMNS)
                            .subtract(30));

            canvas.heightProperty().bind(
                    MiniChartPanel.this.heightProperty()
                            .divide(Math.max(1, rowCount))
                            .subtract(52));

            root.setMinHeight(0);
            root.setMinWidth(0);

            canvas.widthProperty().addListener(
                    (obs, old, now) -> redraw(isSelected()));

            canvas.heightProperty().addListener(
                    (obs, old, now) -> redraw(isSelected()));
        }

        private boolean isSelected() {
            return root.getStyleClass().contains("mini-chart-selected");
        }

        void redraw(boolean selected) {
            root.getStyleClass().remove("mini-chart-selected");

            if (selected) {
                root.getStyleClass().add("mini-chart-selected");
            }

            double change = stock.getTotalPercentChange();

            priceLabel.setText(Formatters.money(stock.getCurrentPrice()));

            changeLabel.setText(Formatters.percent(change));
            changeLabel.getStyleClass().removeAll("gain", "loss", "neutral");
            changeLabel.getStyleClass().add(Formatters.signClass(change));

            draw(change);
        }

        private void draw(double overallChange) {
            double width = canvas.getWidth();
            double height = canvas.getHeight();

            GraphicsContext gc = canvas.getGraphicsContext2D();
            gc.clearRect(0, 0, width, height);

            if (width < 4 || height < 4) {
                return;
            }

            List<Double> history = stock.getPriceHistory();

            if (history.size() < 2) {
                return;
            }

            double min = history.stream()
                    .mapToDouble(Double::doubleValue).min().orElse(0);

            double max = history.stream()
                    .mapToDouble(Double::doubleValue).max().orElse(0);

            double range = max - min;

            if (range <= 0) {
                range = 1;
                min -= 0.5;
            }

            // Middle reference line
            gc.setStroke(GRID);
            gc.setLineWidth(1);
            gc.strokeLine(0, height / 2, width, height / 2);

            Color lineColour = overallChange > 0
                    ? GAIN : overallChange < 0 ? LOSS : FLAT;

            double[] xs = new double[history.size()];
            double[] ys = new double[history.size()];

            for (int i = 0; i < history.size(); i++) {
                xs[i] = (double) i / (history.size() - 1) * width;

                ys[i] = 2 + (1 - (history.get(i) - min) / range)
                        * (height - 4);
            }

            // Fill underneath the line
            gc.setFill(new LinearGradient(
                    0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                    new Stop(0, lineColour.deriveColor(0, 1, 1, 0.30)),
                    new Stop(1, lineColour.deriveColor(0, 1, 1, 0.02))));

            gc.beginPath();
            gc.moveTo(xs[0], height);

            for (int i = 0; i < xs.length; i++) {
                gc.lineTo(xs[i], ys[i]);
            }

            gc.lineTo(xs[xs.length - 1], height);
            gc.closePath();
            gc.fill();

            // Draw the price line
            gc.setStroke(lineColour);
            gc.setLineWidth(1.6);
            gc.beginPath();
            gc.moveTo(xs[0], ys[0]);

            for (int i = 1; i < xs.length; i++) {
                gc.lineTo(xs[i], ys[i]);
            }

            gc.stroke();

            // Dot representing the latest price
            gc.setFill(lineColour);
            gc.fillOval(xs[xs.length - 1] - 2.5,
                    ys[ys.length - 1] - 2.5, 5, 5);
        }
    }
}
