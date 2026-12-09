package org.mossimo.finalprojectsem3final.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mossimo.finalprojectsem3final.model.Difficulty;
import org.mossimo.finalprojectsem3final.model.Game;
import org.mossimo.finalprojectsem3final.model.Stock;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class DailySeedTest {

    @Test
    @DisplayName("The same date always gives the same seed")
    void sameDate_sameSeed() {
        LocalDate date = LocalDate.of(2026, 12, 8);

        assertEquals(DailySeed.forDate(date), DailySeed.forDate(LocalDate.of(2026, 12, 8)));
        assertEquals(20261208L, DailySeed.forDate(date));
    }

    @Test
    @DisplayName("Different dates give different seeds")
    void differentDates_differentSeeds() {
        assertNotEquals(DailySeed.forDate(LocalDate.of(2026, 12, 8)),
                DailySeed.forDate(LocalDate.of(2026, 12, 9)));
        assertNotEquals(DailySeed.forDate(LocalDate.of(2026, 1, 12)),
                DailySeed.forDate(LocalDate.of(2026, 11, 2)));
    }

    @Test
    @DisplayName("Two games from the same daily seed have identical prices after 80 ticks")
    void sameSeed_identicalGames() {
        long seed = DailySeed.forDate(LocalDate.of(2026, 12, 8));
        Game first = Game.seeded(Difficulty.values()[0], seed);
        Game second = Game.seeded(Difficulty.values()[0], seed);

        first.getSimulation().start();
        second.getSimulation().start();
        for (int i = 0; i < 80; i++) {
            first.getSimulation().tick();
            second.getSimulation().tick();
        }

        List<Stock> firstStocks = first.getMarket().getStocks();
        List<Stock> secondStocks = second.getMarket().getStocks();
        for (int i = 0; i < firstStocks.size(); i++) {
            assertEquals(firstStocks.get(i).getCurrentPrice(),
                    secondStocks.get(i).getCurrentPrice(), 0.0);
        }
    }
}
