package org.mossimo.finalprojectsem3final.util;

import java.time.LocalDate;

public final class DailySeed {

    private DailySeed() {
    }

    public static long forDate(LocalDate date) {
        return date.getYear() * 10000L + date.getMonthValue() * 100L + date.getDayOfMonth();
    }

    public static long today() {
        return forDate(LocalDate.now());
    }
}
