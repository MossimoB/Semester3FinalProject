package org.mossimo.finalprojectsem3final.model;

/**
 * One piece of news that happened during the game, with the price change it
 * caused and when it happened
 */
public class NewsEvent {
    private final EventType type;

    private final String symbol;
    private final String companyName;

    private final double percentChange;

    private final int simulationDay;
    private final int simulationHour;

    /**
      * Creates a news event from explicit values
      *
     * @param type           what kind of news it is
     * @param symbol         the affected ticker, or null for market-wide news
     * @param companyName    the affected company, or null for market-wide news
     * @param percentChange  the price change applied, in percent
     * @param simulationDay  the day it happened
     * @param simulationHour the hour it happened
     */
    public NewsEvent(EventType type, String symbol, String companyName,
                     double percentChange, int simulationDay, int simulationHour) {
        this.type = type;
        this.symbol = symbol;
        this.companyName = companyName;
        this.percentChange = percentChange;
        this.simulationDay = simulationDay;
        this.simulationHour = simulationHour;
    }

    /**
      * Creates news about one company
      *
     * @param type          what kind of news it is
     * @param stock         the company it hit
     * @param percentChange the price change applied
     * @param day           the day it happened
     * @param hour          the hour it happened
     * @return news about one company
     */
    public static NewsEvent forCompany(EventType type, Stock stock, double percentChange,
                                       int day, int hour) {
        return new NewsEvent(type, stock.getSymbol(), stock.getCompanyName(),
                percentChange, day, hour);
    }

    /**
      * Creates news that affects every company
      *
     * @param type          boom or crash
     * @param percentChange the price change applied to every company
     * @param day           the day it happened
     * @param hour          the hour it happened
     * @return news about the whole market
     */
    public static NewsEvent forMarket(EventType type, double percentChange, int day, int hour) {
        return new NewsEvent(type, null, null, percentChange, day, hour);
    }

    /** {@return the headline with the company name filled in} */
    public String getHeadline() {
        if (type.isMarketWide()) {
            return type.getHeadlineTemplate();
        }
        return String.format(type.getHeadlineTemplate(), companyName);
    }

    /** {@return the headline followed by the signed percentage, as shown in the ticker} */
    public String getFullText() {
        return String.format("%s   %s%.1f%%", getHeadline(),
                percentChange >= 0 ? "+" : "", percentChange);
    }

    /** {@return true if prices went up} */
    public boolean isPositive() {
        return percentChange > 0;
    }

    /** {@return true if every company was affected} */
    public boolean isMarketWide() {
        return type.isMarketWide();
    }

    /** {@return what kind of news it is} */
    public EventType getType() {
        return type;
    }

    /** {@return the affected ticker, or null for market-wide news} */
    public String getSymbol() {
        return symbol;
    }

    /** {@return the affected company, or null for market-wide news} */
    public String getCompanyName() {
        return companyName;
    }

    /** {@return the price change applied, in percent} */
    public double getPercentChange() {
        return percentChange;
    }

    /** {@return the day it happened} */
    public int getSimulationDay() {
        return simulationDay;
    }

    /** {@return the hour it happened} */
    public int getSimulationHour() {
        return simulationHour;
    }

    @Override
    public String toString() {
        return String.format("Day %d %02d:00  %s", simulationDay, simulationHour, getFullText());
    }
}
