package com.lyvo.strategy;

import java.math.BigDecimal;
import java.time.LocalTime;
import com.lyvo.model.FareRules;

/**
 * Context class for the Strategy pattern that manages the selected strategy
 * and provides a simplified interface for fare calculation.
 */
public class FareCalculator {
    
    private FareCalculationStrategy strategy;
    
    /**
     * Sets the strategy based on the fare rule's ticket type.
     * 
     * @param fareRule The fare rule containing ticket type information
     */
    public void setStrategy(FareRules fareRule) {
        this.strategy = FareCalculationStrategyFactory.createStrategy(fareRule.getTicketType());
    }
    
    /**
     * Explicitly set a strategy.
     * 
     * @param strategy The fare calculation strategy to use
     */
    public void setStrategy(FareCalculationStrategy strategy) {
        this.strategy = strategy;
    }
    
    /**
     * Calculates the fare using the current strategy.
     * 
     * @param fareRule The fare rule containing base fare and discount information
     * @param currentTime The current time to determine if evening discount applies
     * @return The calculated fare after applying all applicable discounts
     */
    public BigDecimal calculateFare(FareRules fareRule, LocalTime currentTime) {
        // Check if it's evening time (after 7 PM)
        boolean isEveningTime = currentTime.getHour() >= 19;
        
        // Make sure a strategy is set
        if (strategy == null) {
            setStrategy(fareRule);
        }
        
        return strategy.calculateFare(fareRule, isEveningTime);
    }
    
    /**
     * Calculates the fare using the current strategy with explicit evening time flag.
     * 
     * @param fareRule The fare rule containing base fare and discount information
     * @param isEveningTime Whether it's evening time
     * @return The calculated fare after applying all applicable discounts
     */
    public BigDecimal calculateFare(FareRules fareRule, boolean isEveningTime) {
        // Make sure a strategy is set
        if (strategy == null) {
            setStrategy(fareRule);
        }
        
        return strategy.calculateFare(fareRule, isEveningTime);
    }
}
