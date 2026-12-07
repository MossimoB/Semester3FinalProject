package org.mossimo.finalprojectsem3final.ui;

import org.mossimo.finalprojectsem3final.model.Stock;

import javafx.geometry.Insets;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;


import java.util.List;
import java.util.function.Consumer;

public class MiniChartPanel extends GridPane{
    private static final int COLUMNS = 3;

    private int rowCount = 1;

    private Consumer<Stock> onSelect = stock -> { };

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

    public void build(List<Stock> stocks) {
        getChildren().clear();
        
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
    }

    public void setOnSelect(Consumer<Stock> onSelect) {
        this.onSelect = (onSelect == null) ? stock -> { } : onSelect;
    }
}
