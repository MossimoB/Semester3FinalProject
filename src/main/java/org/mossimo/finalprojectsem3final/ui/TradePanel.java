package org.mossimo.finalprojectsem3final.ui;

import org.mossimo.finalprojectsem3final.model.PendingOrder;
import org.mossimo.finalprojectsem3final.model.Portfolio;
import org.mossimo.finalprojectsem3final.model.Stock;
import org.mossimo.finalprojectsem3final.model.TradeResult;
import org.mossimo.finalprojectsem3final.util.Formatters;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * Trading controls for the selected company
 */
public class TradePanel extends VBox {

    private static final int MAX_QUANTITY = 1_000_000;

    private final Spinner<Integer> quantitySpinner = new Spinner<>();
    private final Label estimateLabel = new Label();
    private final Label ownedLabel = new Label();
    private final Label messageLabel = new Label();

    private final Button maxButton = new Button("Max");
    private final Button buyButton = new Button("BUY");
    private final Button sellButton = new Button("SELL");

    private final TextField triggerPriceField = new TextField();
    private final Button stopLossButton = new Button("Stop-loss");
    private final Button limitBuyButton = new Button("Limit buy");
    private final ListView<PendingOrder> orderList = new ListView<>();
    private final Button cancelOrderButton = new Button("Cancel");

    private BiConsumer<Double, Integer> onStopLoss = (price, quantity) -> { };
    private BiConsumer<Double, Integer> onLimitBuy = (price, quantity) -> { };
    private Consumer<PendingOrder> onCancelOrder = order -> { };

    /** Called with the quantity when Buy is pressed
     * Set by the dashboard
     */
    private IntConsumer onBuy = quantity -> { };

    /** Called with the quantity when Sell is pressed. */
    private IntConsumer onSell = quantity -> { };

    /** The company currently shown so Max can price it */
    private Stock stock;
    private Portfolio portfolio;

    /** No-arg constructor */
    public TradePanel() {
        setSpacing(6);
        getStyleClass().add("trade-row");

        buildSpinner();

        buyButton.getStyleClass().add("button-buy");
        sellButton.getStyleClass().add("button-sell");
        buyButton.setPrefWidth(92);
        sellButton.setPrefWidth(92);
        maxButton.getStyleClass().add("button-ghost");

        estimateLabel.getStyleClass().add("trade-estimate");
        ownedLabel.getStyleClass().addAll("muted-text", "mono");
        messageLabel.getStyleClass().add("trade-message");
        messageLabel.setWrapText(true);

        Label quantityCaption = new Label("Quantity");
        quantityCaption.getStyleClass().add("muted-text");

        // FlowPane, not HBox because HBox squeezes its children when there is not
        // enough width, which truncated "Quantity" to "Qua..." and the estimate
        // to "= $1,4..." on a narrow panel
        // A FlowPane wraps onto a second line instead, so nothing is ever unreadable
        FlowPane controls = new FlowPane(10, 8,
                quantityCaption, quantitySpinner, maxButton,
                estimateLabel, buyButton, sellButton);
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.setPadding(new Insets(4, 0, 0, 0));

        triggerPriceField.setPromptText("Trigger price");
        triggerPriceField.setPrefWidth(110);
        stopLossButton.getStyleClass().add("button-ghost");
        limitBuyButton.getStyleClass().add("button-ghost");
        cancelOrderButton.getStyleClass().add("button-ghost");
        cancelOrderButton.setDisable(true);

        FlowPane orderControls = new FlowPane(10, 8,
                triggerPriceField, stopLossButton, limitBuyButton);
        orderControls.setAlignment(Pos.CENTER_LEFT);

        orderList.setPrefHeight(80);
        orderList.setPlaceholder(new Label("No pending orders"));

        HBox orderRow = new HBox(10, orderList, cancelOrderButton);
        orderRow.setAlignment(Pos.TOP_LEFT);
        HBox.setHgrow(orderList, javafx.scene.layout.Priority.ALWAYS);

        getChildren().addAll(ownedLabel, controls, orderControls, orderRow, messageLabel);

        wireActions();
    }

    /*
    SETUP
     */
    private void buildSpinner() {
        // A Spinner with no value factory throws a NullPointerException the
        // first time getValue() is called. Setting one is not optional.
        quantitySpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, MAX_QUANTITY, 10));

        quantitySpinner.setEditable(true);
        quantitySpinner.setPrefWidth(104);

        // An editable Spinner does NOT commit typed text until the user presses
        // Enter or tabs away. A player who types 50 and clicks Buy would buy the
        // previous value. Committing on every keystroke fixes it.
        quantitySpinner.getEditor().textProperty().addListener((observable, oldText, newText) -> {
            if (newText == null || newText.isBlank()) {
                return;
            }
            try {
                int typed = Integer.parseInt(newText.trim());
                if (typed >= 1 && typed <= MAX_QUANTITY) {
                    quantitySpinner.getValueFactory().setValue(typed);
                }
            } catch (NumberFormatException ignored) {
                // Letters typed into the box. Leave the last good value alone
                // rather than throwing; the editor will show the bad text until
                // they fix it.
            }
        });

        quantitySpinner.valueProperty().addListener(
                (observable, oldValue, newValue) -> updateEstimate());
    }

    private void wireActions() {
        buyButton.setOnAction(event -> onBuy.accept(getQuantity()));
        sellButton.setOnAction(event -> onSell.accept(getQuantity()));

        stopLossButton.setOnAction(event -> submitOrder(true));
        limitBuyButton.setOnAction(event -> submitOrder(false));
        cancelOrderButton.setOnAction(event -> {
            PendingOrder selected = orderList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                onCancelOrder.accept(selected);
            }
        });
        orderList.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldOrder, newOrder) -> cancelOrderButton.setDisable(newOrder == null));

        // Max fills in the largest affordable quantity. Its value comes from
        // Portfolio.getMaxAffordable, not from a calculation done here.
        maxButton.setOnAction(event -> {
            if (stock == null || portfolio == null) {
                return;
            }
            int affordable = Math.max(1, portfolio.getMaxAffordable(stock));
            quantitySpinner.getValueFactory().setValue(affordable);
        });
    }

    private void submitOrder(boolean stopLoss) {
        double price;
        try {
            price = Double.parseDouble(triggerPriceField.getText().trim());
        } catch (NumberFormatException e) {
            showError("Enter a trigger price like 95.50.");
            return;
        }
        if (price <= 0 || getQuantity() <= 0) {
            showError("The trigger price and quantity must be above zero.");
            return;
        }
        if (stopLoss) {
            onStopLoss.accept(price, getQuantity());
        } else {
            onLimitBuy.accept(price, getQuantity());
        }
        triggerPriceField.clear();
    }

    private void showError(String message) {
        messageLabel.setText(message);
        messageLabel.getStyleClass().removeAll("gain", "loss");
        messageLabel.getStyleClass().add("loss");
    }

    /*
    UPDATING
     */
    /** Points the panel at a company and the player's account */
    public void update(Stock stock, Portfolio portfolio) {
        this.stock = stock;
        this.portfolio = portfolio;

        boolean hasStock = stock != null;
        buyButton.setDisable(!hasStock);
        sellButton.setDisable(!hasStock);
        maxButton.setDisable(!hasStock);
        stopLossButton.setDisable(!hasStock);
        limitBuyButton.setDisable(!hasStock);

        if (!hasStock) {
            ownedLabel.setText("");
            estimateLabel.setText("");
            return;
        }

        int owned = portfolio.getSharesOwned(stock.getSymbol());
        ownedLabel.setText(String.format("You own %s %s   ·   you can afford %s",
                Formatters.shares(owned),
                stock.getSymbol(),
                Formatters.shares(portfolio.getMaxAffordable(stock))));

        updateEstimate();
    }

    /** Recalculates the cost of the current quantity */
    private void updateEstimate() {
        if (stock == null || quantitySpinner.getValue() == null) {
            estimateLabel.setText("");
            return;
        }
        double cost = getQuantity() * stock.getCurrentPrice();
        estimateLabel.setText("= " + Formatters.money(cost));
    }

    /**
     * Shows the outcome of a trade in the inline message label
     *
     * <p>Green for a completed trade, red for a rejected one. Not a dialog: see
     * the note at the top of Dialogs
     */
    public void showResult(TradeResult result) {
        messageLabel.setText(result.getMessage());
        messageLabel.getStyleClass().removeAll("gain", "loss");
        messageLabel.getStyleClass().add(result.isSuccessful() ? "gain" : "loss");
    }

    /** Hides the last trade message */
    public void clearMessage() {
        messageLabel.setText("");
    }

    /** Switches the whole panel off when the game ends */
    public void setTradingEnabled(boolean enabled) {
        buyButton.setDisable(!enabled);
        sellButton.setDisable(!enabled);
        maxButton.setDisable(!enabled);
        stopLossButton.setDisable(!enabled);
        limitBuyButton.setDisable(!enabled);
        triggerPriceField.setDisable(!enabled);
        quantitySpinner.setDisable(!enabled);
    }

    public void setOrders(List<PendingOrder> orders) {
        if (orderList.getItems().equals(orders)) {
            return;
        }
        orderList.getItems().setAll(orders);
    }

    public void setOnStopLoss(BiConsumer<Double, Integer> onStopLoss) {
        this.onStopLoss = (onStopLoss == null) ? (price, quantity) -> { } : onStopLoss;
    }

    public void setOnLimitBuy(BiConsumer<Double, Integer> onLimitBuy) {
        this.onLimitBuy = (onLimitBuy == null) ? (price, quantity) -> { } : onLimitBuy;
    }

    public void setOnCancelOrder(Consumer<PendingOrder> onCancelOrder) {
        this.onCancelOrder = (onCancelOrder == null) ? order -> { } : onCancelOrder;
    }

    /*
    ACCESS
     */
    /** The quantity currently in the box, never less than 0. */
    public int getQuantity() {
        Integer value = quantitySpinner.getValue();
        return value == null ? 0 : value;
    }

    /**
     * Sets what the Buy button does
     *
     * @param onBuy called with the quantity when Buy is pressed
     */
    public void setOnBuy(IntConsumer onBuy) {
        this.onBuy = (onBuy == null) ? quantity -> { } : onBuy;
    }

    /**
     * Sets what the Sell button does
     *
     * @param onSell called with the quantity when Sell is pressed
     */
    public void setOnSell(IntConsumer onSell) {
        this.onSell = (onSell == null) ? quantity -> { } : onSell;
    }
}
