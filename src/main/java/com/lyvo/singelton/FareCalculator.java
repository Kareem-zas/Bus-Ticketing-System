package com.lyvo.singelton;

/**
 * A utility class that demonstrates how to use the FareConfig singleton
 * in different components of the application.
 */
public class FareCalculator {
    
    /**
     * Calculate the base fare for a trip based on travel type
     * @param travelType The type of travel (CITY or INTER_CITY)
     * @return The base fare
     */
    public static double calculateBaseFare(String travelType) {
        // Get the singleton instance
        FareConfig fareConfig = FareConfig.getInstance();
        
        // Get the base fare for the travel type
        return fareConfig.getBaseFare(travelType);
    }
    
    /**
     * Calculate the discounted fare for a trip
     * @param travelType The type of travel (CITY or INTER_CITY)
     * @param discountType The type of discount to apply (STUDENT, SENIOR, GROUP)
     * @return The discounted fare
     */
    public static double calculateFare(String travelType, String discountType) {
        // Get the singleton instance
        FareConfig fareConfig = FareConfig.getInstance();
        
        // Get the base fare
        double baseFare = fareConfig.getBaseFare(travelType);
        
        // Calculate and return the discounted fare
        return fareConfig.calculateDiscountedFare(baseFare, discountType);
    }
    
    /**
     * Calculate the total fare for multiple passengers
     * @param travelType The type of travel (CITY or INTER_CITY)
     * @param passengerTypes Array of passenger types for discount calculation
     * @return The total fare for all passengers
     */
    public static double calculateTotalFare(String travelType, String[] passengerTypes) {
        double totalFare = 0.0;
        
        // Calculate fare for each passenger
        for (String passengerType : passengerTypes) {
            totalFare += calculateFare(travelType, passengerType);
        }
        
        // Apply group discount if applicable (3 or more passengers)
        if (passengerTypes.length >= 3) {
            FareConfig fareConfig = FareConfig.getInstance();
            double groupDiscountRate = fareConfig.getDiscount("GROUP");
            totalFare = totalFare * (1 - groupDiscountRate);
        }
        
        return totalFare;
    }
}
