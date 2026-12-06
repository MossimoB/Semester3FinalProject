package org.mossimo.finalprojectsem3final.model;

public enum EventType {
    PRODUCT_LAUNCH("Product launch", 5.0, 10.0, false,
            "%s unveils a product that analysts did not see coming."),

    NEW_CONTRACT("New contract", 3.0, 7.0, false,
            "%s signs a multi-year supply contract."),

    STRONG_EARNINGS("Strong earnings", 4.0, 9.0, false,
            "%s reports quarterly earnings well above expectations."),

    BAD_EARNINGS("Bad earnings", -10.0, -5.0, false,
            "%s misses its earnings forecast by a wide margin."),

    PRODUCTION_PROBLEM("Production problem", -8.0, -4.0, false,
            "%s halts production after a fault is found on the line."),

    REGULATORY_TROUBLE("Regulatory trouble", -12.0, -6.0, false,
            "Regulators open a formal investigation into %s."),

    MARKET_BOOM("Market boom", 2.0, 5.0, true,
            "Confidence returns to the market. Everything is up."),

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

    public boolean isPositive() {
        return maxPercent > 0;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getMinPercent() {
        return minPercent;
    }

    public double getMaxPercent() {
        return maxPercent;
    }

    public boolean isMarketWide() {
        return marketWide;
    }

    public String getHeadlineTemplate() {
        return headlineTemplate;
    }

    public static EventType[] singleCompanyTypes() {
        return new EventType[]{
                PRODUCT_LAUNCH, NEW_CONTRACT, STRONG_EARNINGS,
                BAD_EARNINGS, PRODUCTION_PROBLEM, REGULATORY_TROUBLE};
    }

    public static EventType[] marketWideTypes() {
        return new EventType[]{MARKET_BOOM, MARKET_CRASH};
    }

    @Override
    public String toString() {
        return displayName;
    }
}
