package com.lyvo.strategy;

import java.math.BigDecimal;
import com.lyvo.model.FareRules;

/**
 * Strategy interface that defines the common contract for different fare calculation strategies.
 * Each concrete strategy will implement this interface to provide specific fare calculation logic.
 */
public interface FareCalculationStrategy {
    
    /**
     * Calculate the fare based on the fare rules and current time conditions.
     * 
     * @param fareRule The fare rule containing base fare and discount information
     * @param isEveningTime Whether it's evening time (after 7 PM)
     * @return The calculated fare after applying all applicable discounts
     */
    BigDecimal calculateFare(FareRules fareRule, boolean isEveningTime);
}
