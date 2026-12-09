package org.mossimo.finalprojectsem3final.ui.chart;

import org.mossimo.finalprojectsem3final.model.Simulation;

import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;

import java.util.List;

/**
 * Builds the results-screen chart of the player's account value at each daily
 * close, with flat lines for the starting balance and the target
 */
public class PortfolioChartBuilder {

    private final LineChart<Number, Number> chart;
    private final NumberAxis xAxis;
    private final NumberAxis yAxis;

    /** Creates the empty chart and its axes */
    public PortfolioChartBuilder() {
        xAxis = new NumberAxis();
        xAxis.setLabel("Day");
        xAxis.setForceZeroInRange(false);
        xAxis.setMinorTickVisible(false);

        xAxis.setAutoRanging(false);
        xAxis.setTickUnit(1);

        yAxis = new NumberAxis();
        yAxis.setLabel("Account value");
        yAxis.setForceZeroInRange(false);
        yAxis.setMinorTickVisible(false);

        chart = new LineChart<>(xAxis, yAxis);
        chart.setAnimated(false);

        chart.setCreateSymbols(true);
        chart.getStyleClass().add("chart-with-symbols");

        chart.setLegendVisible(true);
    }

    /** {@return the chart node, ready to place in a layout} */
    public LineChart<Number, Number> getChart() {
        return chart;
    }

    /**
     * Replaces the chart's data with the game's daily values
     *
     * @param simulation a game with at least one completed day
     */
    public void show(Simulation simulation) {
        chart.getData().clear();

        List<Double> dailyValues = simulation.getDailyValueHistory();

        if (dailyValues.isEmpty()) {
            return;
        }

        double startingCash = simulation.getPortfolio().getStartingCash();
        double target = simulation.getTargetValue();
        int days = dailyValues.size();

        xAxis.setLowerBound(0);
        xAxis.setUpperBound(days);

        // Target line
        XYChart.Series<Number, Number> targetLine = new XYChart.Series<>();
        targetLine.setName("Target");
        targetLine.getData().add(new XYChart.Data<>(0, target));
        targetLine.getData().add(new XYChart.Data<>(days, target));

        // Starting balance
        XYChart.Series<Number, Number> startLine = new XYChart.Series<>();
        startLine.setName("Started with");
        startLine.getData().add(new XYChart.Data<>(0, startingCash));
        startLine.getData().add(new XYChart.Data<>(days, startingCash));

        // Player's account value
        XYChart.Series<Number, Number> playerLine = new XYChart.Series<>();
        playerLine.setName("Your account");

        playerLine.getData().add(new XYChart.Data<>(0, startingCash));

        for (int day = 0; day < days; day++) {
            playerLine.getData().add(
                    new XYChart.Data<>(day + 1, dailyValues.get(day)));
        }

        chart.getData().add(targetLine);
        chart.getData().add(startLine);
        chart.getData().add(playerLine);

        fitYAxis(dailyValues, startingCash, target);
    }

    private void fitYAxis(List<Double> values, double startingCash, double target) {
        double low = Math.min(
                values.stream().mapToDouble(Double::doubleValue).min().orElse(0),
                Math.min(startingCash, target));

        double high = Math.max(
                values.stream().mapToDouble(Double::doubleValue).max().orElse(0),
                Math.max(startingCash, target));

        double padding = Math.max(200, (high - low) * 0.12);

        yAxis.setAutoRanging(false);
        yAxis.setLowerBound(Math.max(0, low - padding));
        yAxis.setUpperBound(high + padding);
        yAxis.setTickUnit(Math.max(250,
                Math.round((high - low + 2 * padding) / 6 / 250) * 250));
    }
}
