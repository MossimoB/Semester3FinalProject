package org.mossimo.finalprojectsem3final.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mossimo.finalprojectsem3final.model.Portfolio;
import org.mossimo.finalprojectsem3final.model.Stock;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvExporterTest {

    private Stock stock() {
        return new Stock("NVT", "NovaTech", "Technology", "Test.", 100.50, 0.06, 0.002);
    }

    @Test
    @DisplayName("No trades gives only the header row")
    void noTrades_onlyHeader() {
        List<String> lines = CsvExporter.toCsv(List.of()).lines().toList();

        assertEquals(List.of("Day,Hour,Type,Symbol,Shares,Price,Total"), lines);
    }

    @Test
    @DisplayName("One buy gives two lines and the second starts with the day and BUY")
    void oneBuy_twoLines() {
        Portfolio portfolio = new Portfolio(10_000.00);
        portfolio.buy(stock(), 10, 3, 11);

        List<String> lines = CsvExporter.toCsv(portfolio.getTransactions()).lines().toList();

        assertEquals(2, lines.size());
        assertTrue(lines.get(1).startsWith("3,11,BUY,NVT,10,"));
        assertEquals("3,11,BUY,NVT,10,100.50,1005.00", lines.get(1));
    }

    @Test
    @DisplayName("A sell is written as SELL")
    void sell_writtenAsSell() {
        Portfolio portfolio = new Portfolio(10_000.00);
        Stock stock = stock();
        portfolio.buy(stock, 10, 1, 9);
        portfolio.sell(stock, 4, 2, 10);

        List<String> lines = CsvExporter.toCsv(portfolio.getTransactions()).lines().toList();

        assertEquals(3, lines.size());
        assertTrue(lines.get(2).startsWith("2,10,SELL,NVT,4,"));
    }

    @Test
    @DisplayName("Prices use a dot even when the default locale uses a comma")
    void prices_useDot() {
        java.util.Locale original = java.util.Locale.getDefault();
        java.util.Locale.setDefault(java.util.Locale.FRANCE);
        try {
            Portfolio portfolio = new Portfolio(10_000.00);
            portfolio.buy(stock(), 10, 1, 9);

            String csv = CsvExporter.toCsv(portfolio.getTransactions());

            assertTrue(csv.contains("100.50"));
            assertFalse(csv.contains("100,50"));
        } finally {
            java.util.Locale.setDefault(original);
        }
    }
}
