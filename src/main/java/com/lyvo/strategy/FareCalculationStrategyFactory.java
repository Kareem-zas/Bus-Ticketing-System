package com.lyvo.strategy;

import com.lyvo.model.FareRules.TicketType;

/**
 * Factory class for creating appropriate fare calculation strategies based on ticket type.
 */
public class FareCalculationStrategyFactory {
    
    /**
     * Creates and returns the appropriate fare calculation strategy for the given ticket type.
     *
     * @param ticketType The type of ticket for which to create a strategy
     * @return The appropriate fare calculation strategy
     */
    public static FareCalculationStrategy createStrategy(TicketType ticketType) {
        switch (ticketType) {
            case ONE_TRIP:
                return new OneTrip();
            case DAILY_PASS:
                return new DailyPass();
            case WEEKLY_PASS:
                return new WeeklyPass();
            case MONTHLY_PASS:
                return new MonthlyPass();
            default:
                throw new IllegalArgumentException("Unsupported ticket type: " + ticketType);
        }
    }
}
