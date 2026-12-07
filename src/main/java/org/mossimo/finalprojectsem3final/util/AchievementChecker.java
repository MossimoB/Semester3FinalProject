package org.mossimo.finalprojectsem3final.util;

import org.mossimo.finalprojectsem3final.model.Achievement;
import org.mossimo.finalprojectsem3final.model.Game;
import org.mossimo.finalprojectsem3final.model.Portfolio;

import java.util.EnumSet;
import java.util.Set;

public class AchievementChecker {

    private static final int ACTIVE_TRADER_TRADES = 20;
    private static final int PATIENT_TRADES = 5;

    private AchievementChecker() {
    }

    public static Set<Achievement> check(Game game) {
        Set<Achievement> earned = EnumSet.noneOf(Achievement.class);

        Portfolio portfolio = game.getPortfolio();

        // Outcome

        if (game.getSimulation().hasWon()) {
            earned.add(Achievement.TARGET_REACHED);
        }

        if (game.getSimulation().beatTheMarket()) {
            earned.add(Achievement.BEAT_THE_MARKET);
        }

        if (portfolio.getTotalValue() >= portfolio.getStartingCash() * 2) {
            earned.add(Achievement.DOUBLED_UP);
        }

        // Behaviour

        if (portfolio.getTradeCount() >= ACTIVE_TRADER_TRADES) {
            earned.add(Achievement.ACTIVE_TRADER);
        }

        if (game.getSimulation().hasWon()
                && portfolio.getTradeCount() <= PATIENT_TRADES) {
            earned.add(Achievement.PATIENT);
        }

        return earned;
    }
}
