package org.mossimo.finalprojectsem3final.util;

import org.mossimo.finalprojectsem3final.model.Transaction;

import java.util.List;
import java.util.Locale;

public final class CsvExporter {

    private static final String HEADER = "Day,Hour,Type,Symbol,Shares,Price,Total";

    private CsvExporter() {
    }

    public static String toCsv(List<Transaction> transactions) {
        StringBuilder csv = new StringBuilder(HEADER).append('\n');

        for (Transaction transaction : transactions) {
            csv.append(String.format(Locale.ROOT, "%d,%d,%s,%s,%d,%.2f,%.2f\n",
                    transaction.getSimulationDay(),
                    transaction.getSimulationHour(),
                    transaction.isBuy() ? "BUY" : "SELL",
                    transaction.getSymbol(),
                    transaction.getShares(),
                    transaction.getPricePerShare(),
                    transaction.getTotal()));
        }

        return csv.toString();
    }
}
