package org.mossimo.finalprojectsem3final.util;

/**
 * Number and text formatting shared by every screen.
 *
 * <p>No JavaFX imports, so this stays testable and could be reused by the
 * console demos (later)
 */
public class Formatters {
    private Formatters() {
    }

    /*
            money
     */

    /**
     * Dollars with a thousands separator and two decimals
     *
     * <p>1234.5   →  "$1,234.50"
     * -1234.5  →  "-$1,234.50"
     *
     * <p>The minus sign goes before the dollar sign, not after it
     */
    public static String money(double amount) {
        String sign = amount < 0 ? "-" : "";
        return String.format("%s$%,.2f", sign, Math.abs(amount));
    }

    /**
     * Money with an explicit + or - sign, for profit and loss columns
     *
     * <p>400.0   →  "+$400.00"
     * -30.0   →  "-$30.00"
     */
    public static String signedMoney(double amount) {
        String sign = amount < 0 ? "-" : "+";
        return String.format("%s$%,.2f", sign, Math.abs(amount));
    }

    /**
     * Money rounded to whole dollars (used where space is tight)
     *
     * <p>15000.0  →  "$15,000"
     */
    public static String wholeMoney(double amount) {
        String sign = amount < 0 ? "-" : "";
        return String.format("%s$%,.0f", sign, Math.abs(amount));
    }

    /*
            percentages
     */

    /**
     * A percentage with an explicit sign
     *
     * <p>2.4    →  "+2.40%"
     * -1.1   →  "-1.10%"
     *  0.0   →  "+0.00%"
     *
     * <p>{@code %+.2f} handles the sign automatically, including keeping the
     * plus on zero, which keeps a column of numbers aligned
     */
    public static String percent(double value) {
        return String.format("%+.2f%%", value);
    }

    /**
     * A percentage with no sign, for things that cannot be negative
     * */
    public static String plainPercent(double value) {
        return String.format("%.1f%%", value);
    }

    /*
            shares and counts
     */

    /**
     * A share count, or an em dash if zero
     *
     * <p>A column of zeros is visually messy. "–" reads as "nothing here" and lets
     * the eye skip straight to the rows that matter
     */
    public static String shares(int count) {
        return count == 0 ? "–" : String.format("%,d", count);
    }

    /*
            time
     */


    /**
     * The simulation clock
     *
     * <p>clock(4, 10, 11)  →  "Day 4 / 10   11:00"
     */
    public static String clock(int day, int totalDays, int hour) {
        return String.format("Day %d / %d   %02d:00", day, totalDays, hour);
    }

    /*
            CSS helpers
     */

    /**
     * The CSS class name for a number's sign: {"gain"}, {"loss"}, or
     * {"neutral"}
     *
     * <p>This is so the colour rule lives in one place
     * rather than being re-decided every time in the
     * future of the build
     */
    public static String signClass(double value) {
        if (value > 0) {
            return "gain";
        }
        if (value < 0) {
            return "loss";
        }
        return "neutral";
    }

    /**
     * Shortens a long string with an ellipsis
     *
     * <p>truncate("Artificial Intelligence", 12)  →  "Artificial…"
     */
    public static String truncate(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, Math.max(0, maxLength - 1)) + "…";
    }
}
