package com.lyvo.strategy;

import java.math.BigDecimal;
import java.time.LocalTime;
import com.lyvo.model.FareRules;
import com.lyvo.model.FareRules.TicketType;
import com.lyvo.model.FareRules.TravelType;
import com.lyvo.model.FareRules.UserCategory;

/**
 * Utility class that demonstrates how to use the fare calculation strategy pattern.
 * This class provides example usage and simple predefined fare rules.
 */
public class FareCalculationExample {
    
    /**
     * Example method showing how to use the strategy pattern for fare calculation.
     */
    public static void main(String[] args) {
        // Create sample fare rules
        FareRules cityOneTrip = createFareRule(TravelType.CITY, TicketType.ONE_TRIP, 
                                             new BigDecimal("2.50"), UserCategory.REGULAR, 0, 15);
                                             
        FareRules cityOneTrip_student = createFareRule(TravelType.CITY, TicketType.ONE_TRIP, 
                                                    new BigDecimal("2.50"), UserCategory.STUDENT, 20, 15);
                                                    
        FareRules intercityMonthly_senior = createFareRule(TravelType.INTER_CITY, TicketType.MONTHLY_PASS, 
                                                        new BigDecimal("100.00"), UserCategory.SENIOR, 30, 0);
        
        // Create fare calculator
        FareCalculator calculator = new FareCalculator();
        
        // Calculate fares at different times and for different user categories
        LocalTime morningTime = LocalTime.of(10, 0); // 10:00 AM
        LocalTime eveningTime = LocalTime.of(20, 0); // 8:00 PM
        
        // Regular user, one trip, morning
        calculator.setStrategy(cityOneTrip);
        BigDecimal fare1 = calculator.calculateFare(cityOneTrip, morningTime);
        System.out.println("Regular user, city one-trip, morning: $" + fare1);
        
        // Regular user, one trip, evening
        BigDecimal fare2 = calculator.calculateFare(cityOneTrip, eveningTime);
        System.out.println("Regular user, city one-trip, evening: $" + fare2);
        
        // Student user, one trip, evening
        calculator.setStrategy(cityOneTrip_student);
        BigDecimal fare3 = calculator.calculateFare(cityOneTrip_student, eveningTime);
        System.out.println("Student user, city one-trip, evening: $" + fare3);
        
        // Senior user, monthly pass, inter-city (time doesn't matter for passes)
        calculator.setStrategy(intercityMonthly_senior);
        BigDecimal fare4 = calculator.calculateFare(intercityMonthly_senior, eveningTime);
        System.out.println("Senior user, inter-city monthly pass: $" + fare4);
    }
    
    /**
     * Helper method to create fare rule instances.
     */
    private static FareRules createFareRule(
            TravelType travelType, 
            TicketType ticketType, 
            BigDecimal baseFare, 
            UserCategory userCategory, 
            int userDiscountPercent, 
            int eveningDiscountPercent) {
        
        return new FareRules(
            0, // dummy id
            travelType, 
            ticketType, 
            baseFare, 
            userCategory, 
            userDiscountPercent, 
            eveningDiscountPercent
        );
    }
}
