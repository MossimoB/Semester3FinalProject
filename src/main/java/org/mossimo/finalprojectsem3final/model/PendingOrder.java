package org.mossimo.finalprojectsem3final.model;

public class PendingOrder {

    public enum Type {
        STOP_LOSS("Stop-loss"),
        LIMIT_BUY("Limit buy");

        private final String label;

        Type(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private final String symbol;
    private final Type type;
    private final double triggerPrice;
    private final int quantity;

    public PendingOrder(String symbol, Type type, double triggerPrice, int quantity) {
        this.symbol = symbol;
        this.type = type;
        this.triggerPrice = triggerPrice;
        this.quantity = quantity;
    }

    public String getSymbol() {
        return symbol;
    }

    public Type getType() {
        return type;
    }

    public double getTriggerPrice() {
        return triggerPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        return String.format("%s %d %s at $%,.2f", type.getLabel(), quantity, symbol, triggerPrice);
    }
}
