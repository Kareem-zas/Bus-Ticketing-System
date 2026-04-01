package com.lyvo.strategy;

import java.math.BigDecimal;
import com.lyvo.model.FareRules;

/**
 * Concrete strategy for calculating weekly pass tickets.
 * Applies only user category discount, no evening discount.
 */
public class WeeklyPass implements FareCalculationStrategy {
    
    @Override
    public BigDecimal calculateFare(FareRules fareRule, boolean isEveningTime) {
        BigDecimal fare = fareRule.getBaseFare();
        
        // For pass tickets, only apply user category discount
        if (fareRule.getUserDiscountPercent() > 0) {
            BigDecimal discountAmount = fare.multiply(
                BigDecimal.valueOf(fareRule.getUserDiscountPercent() / 100.0));
            fare = fare.subtract(discountAmount);
        }
        
        // Weekly passes do not have evening discounts
        return fare;
    }
}
