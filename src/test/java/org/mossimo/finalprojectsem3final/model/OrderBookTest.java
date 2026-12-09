package org.mossimo.finalprojectsem3final.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mossimo.finalprojectsem3final.util.PriceGenerator;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderBookTest {

    private static final double TOLERANCE = 0.001;

    private Market market;
    private Stock stock;
    private Portfolio portfolio;
    private OrderBook book;

    @BeforeEach
    void setUp() {
        market = new Market(new PriceGenerator(1L));
        stock = new Stock("NVT", "NovaTech", "Technology", "Test.", 100.00, 0.06, 0.002);
        market.addStock(stock);
        portfolio = new Portfolio(10_000.00);
        book = new OrderBook();
    }

    @Test
    @DisplayName("A stop-loss above the price sells on the next tick")
    void stopLoss_aboveCurrentPrice_fills() {
        portfolio.buy(stock, 10, 1, 9);
        book.add(new PendingOrder("NVT", PendingOrder.Type.STOP_LOSS, 105.00, 10));

        List<TradeResult> results = book.process(market, portfolio, 1, 10);

        assertEquals(1, results.size());
        assertTrue(results.get(0).isSuccessful());
        assertEquals(0, portfolio.getSharesOwned("NVT"));
        assertEquals(0, book.size());
    }

    @Test
    @DisplayName("A stop-loss below the price does not fill")
    void stopLoss_belowCurrentPrice_doesNotFill() {
        portfolio.buy(stock, 10, 1, 9);
        book.add(new PendingOrder("NVT", PendingOrder.Type.STOP_LOSS, 90.00, 10));

        List<TradeResult> results = book.process(market, portfolio, 1, 10);

        assertTrue(results.isEmpty());
        assertEquals(10, portfolio.getSharesOwned("NVT"));
        assertEquals(1, book.size());
    }

    @Test
    @DisplayName("A limit buy fills when the price drops to the trigger")
    void limitBuy_atOrBelowTrigger_fills() {
        book.add(new PendingOrder("NVT", PendingOrder.Type.LIMIT_BUY, 100.00, 5));

        List<TradeResult> results = book.process(market, portfolio, 1, 10);

        assertEquals(1, results.size());
        assertTrue(results.get(0).isSuccessful());
        assertEquals(5, portfolio.getSharesOwned("NVT"));
        assertEquals(9_500.00, portfolio.getCash(), TOLERANCE);
    }

    @Test
    @DisplayName("A limit buy with too little cash is rejected and removed")
    void limitBuy_tooLittleCash_isRejectedAndRemoved() {
        book.add(new PendingOrder("NVT", PendingOrder.Type.LIMIT_BUY, 100.00, 1_000));

        List<TradeResult> results = book.process(market, portfolio, 1, 10);

        assertEquals(1, results.size());
        assertFalse(results.get(0).isSuccessful());
        assertEquals(0, portfolio.getSharesOwned("NVT"));
        assertEquals(0, book.size());
    }

    @Test
    @DisplayName("A cancelled order never fills")
    void cancelledOrder_neverFills() {
        PendingOrder order = new PendingOrder("NVT", PendingOrder.Type.LIMIT_BUY, 100.00, 5);
        book.add(order);

        assertTrue(book.cancel(order));
        List<TradeResult> results = book.process(market, portfolio, 1, 10);

        assertTrue(results.isEmpty());
        assertEquals(0, portfolio.getSharesOwned("NVT"));
    }

    @Test
    @DisplayName("An order fills once only")
    void order_fillsOnceOnly() {
        book.add(new PendingOrder("NVT", PendingOrder.Type.LIMIT_BUY, 100.00, 5));

        book.process(market, portfolio, 1, 10);
        List<TradeResult> second = book.process(market, portfolio, 1, 11);

        assertTrue(second.isEmpty());
        assertEquals(5, portfolio.getSharesOwned("NVT"));
    }

    @Test
    @DisplayName("A simulation tick runs the order book")
    void simulationTick_processesOrders() {
        Game game = Game.seededNoEvents(Difficulty.values()[0], 7L);
        Stock first = game.getMarket().getStocks().get(0);
        game.getSimulation().getOrderBook().add(
                new PendingOrder(first.getSymbol(), PendingOrder.Type.LIMIT_BUY, 1_000_000.00, 1));
        game.getSimulation().start();

        game.getSimulation().tick();

        assertEquals(1, game.getPortfolio().getSharesOwned(first.getSymbol()));
        assertEquals(0, game.getSimulation().getOrderBook().size());
    }
}
