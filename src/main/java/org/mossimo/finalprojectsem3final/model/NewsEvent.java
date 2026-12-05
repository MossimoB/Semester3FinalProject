package org.mossimo.finalprojectsem3final.model;

public class NewsEvent {
    private final EventType type;

    private final String symbol;
    private final String companyName;

    private final double percentChange;

    private final int simulationDay;
    private final int simulationHour;

    public NewsEvent(EventType type, String symbol, String companyName,
                     double percentChange, int simulationDay, int simulationHour) {
        this.type = type;
        this.symbol = symbol;
        this.companyName = companyName;
        this.percentChange = percentChange;
        this.simulationDay = simulationDay;
        this.simulationHour = simulationHour;
    }

    public static NewsEvent forCompany(EventType type, Stock stock, double percentChange,
                                       int day, int hour) {
        return new NewsEvent(type, stock.getSymbol(), stock.getCompanyName(),
                percentChange, day, hour);
    }

    public static NewsEvent forMarket(EventType type, double percentChange, int day, int hour) {
        return new NewsEvent(type, null, null, percentChange, day, hour);
    }

    public String getHeadline() {
        if (type.isMarketWide()) {
            return type.getHeadlineTemplate();
        }
        return String.format(type.getHeadlineTemplate(), companyName);
    }

    public String getFullText() {
        return String.format("%s   %s%.1f%%", getHeadline(),
                percentChange >= 0 ? "+" : "", percentChange);
    }

    public boolean isPositive() {
        return percentChange > 0;
    }

    public boolean isMarketWide() {
        return type.isMarketWide();
    }

    public EventType getType() {
        return type;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getCompanyName() {
        return companyName;
    }

    public double getPercentChange() {
        return percentChange;
    }

    public int getSimulationDay() {
        return simulationDay;
    }

    public int getSimulationHour() {
        return simulationHour;
    }

    @Override
    public String toString() {
        return String.format("Day %d %02d:00  %s", simulationDay, simulationHour, getFullText());
    }
}
