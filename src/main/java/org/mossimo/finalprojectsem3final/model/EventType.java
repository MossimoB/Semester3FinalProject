package org.mossimo.finalprojectsem3final.model;

/**
 * The kinds of news that can hit the market, each with the range of price
 * change it causes and a headline template
 *
 * <p>Six types affect one company. Two (boom and crash) affect every company
 */
public enum EventType {
    /** One company jumps 5% to 10% */
    PRODUCT_LAUNCH("Product launch", 5.0, 10.0, false,
            "%s unveils a product that analysts did not see coming."),

    /** One company rises 3% to 7% */
    NEW_CONTRACT("New contract", 3.0, 7.0, false,
            "%s signs a multi-year supply contract."),

    /** One company rises 4% to 9% */
    STRONG_EARNINGS("Strong earnings", 4.0, 9.0, false,
            "%s reports quarterly earnings well above expectations."),

    /** One company falls 5% to 10% */
    BAD_EARNINGS("Bad earnings", -10.0, -5.0, false,
            "%s misses its earnings forecast by a wide margin."),

    /** One company falls 4% to 8% */
    PRODUCTION_PROBLEM("Production problem", -8.0, -4.0, false,
            "%s halts production after a fault is found on the line."),

    /** One company falls 6% to 12% */
    REGULATORY_TROUBLE("Regulatory trouble", -12.0, -6.0, false,
            "Regulators open a formal investigation into %s."),

    /** Every company rises 2% to 5% */
    MARKET_BOOM("Market boom", 2.0, 5.0, true,
            "Confidence returns to the market. Everything is up."),

    /** Every company falls 3% to 7% */
    MARKET_CRASH("Market crash", -7.0, -3.0, true,
            "A sell-off sweeps the market. Everything is down.");

    private final String displayName;
    private final double minPercent;
    private final double maxPercent;

    private final boolean marketWide;

    private final String headlineTemplate;

    EventType(String displayName, double minPercent, double maxPercent,
              boolean marketWide, String headlineTemplate) {
        this.displayName = displayName;
        this.minPercent = minPercent;
        this.maxPercent = maxPercent;
        this.marketWide = marketWide;
        this.headlineTemplate = headlineTemplate;
    }

    /** {@return true if this kind of news pushes prices up} */
    public boolean isPositive() {
        return maxPercent > 0;
    }

    /** {@return a short name for the event type} */
    public String getDisplayName() {
        return displayName;
    }

    /** {@return the smallest price change this event can cause, in percent} */
    public double getMinPercent() {
        return minPercent;
    }

    /** {@return the largest price change this event can cause, in percent} */
    public double getMaxPercent() {
        return maxPercent;
    }

    /** {@return true if the event moves every company instead of one} */
    public boolean isMarketWide() {
        return marketWide;
    }

    /** {@return the headline, with {@code %s} where the company name goes} */
    public String getHeadlineTemplate() {
        return headlineTemplate;
    }

    /** {@return the six types that affect a single company} */
    public static EventType[] singleCompanyTypes() {
        return new EventType[]{
                PRODUCT_LAUNCH, NEW_CONTRACT, STRONG_EARNINGS,
                BAD_EARNINGS, PRODUCTION_PROBLEM, REGULATORY_TROUBLE};
    }

    /** {@return the two types that affect the whole market} */
    public static EventType[] marketWideTypes() {
        return new EventType[]{MARKET_BOOM, MARKET_CRASH};
    }

    @Override
    public String toString() {
        return displayName;
    }
}
