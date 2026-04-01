package com.lyvo.strategy;

import java.math.BigDecimal;
import com.lyvo.model.FareRules;

/**
 * Concrete strategy for calculating one-trip tickets.
 * Applies user category discount and evening discount if applicable.
 */
public class OneTrip implements FareCalculationStrategy {
    
    @Override
    public BigDecimal calculateFare(FareRules fareRule, boolean isEveningTime) {
        BigDecimal fare = fareRule.getBaseFare();
        
        // Apply user category discount (student or senior)
        if (fareRule.getUserDiscountPercent() > 0) {
            BigDecimal discountAmount = fare.multiply(
                BigDecimal.valueOf(fareRule.getUserDiscountPercent() / 100.0));
            fare = fare.subtract(discountAmount);
        }
        
        // Apply evening discount if applicable
        if (isEveningTime && fareRule.getEveningDiscountPercent() > 0) {
            BigDecimal discountAmount = fareRule.getBaseFare().multiply(
                BigDecimal.valueOf(fareRule.getEveningDiscountPercent() / 100.0));
            fare = fare.subtract(discountAmount);
        }
        
        return fare;
    }
}
