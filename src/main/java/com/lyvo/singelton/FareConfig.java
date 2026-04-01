package com.lyvo.singelton;

import jakarta.servlet.ServletContext;
import java.util.HashMap;
import java.util.Map;

/**
 * FareConfig class implements the Singleton pattern to manage fare configuration.
 * This class loads base fares and discount percentages from web.xml configuration once
 * and provides them to the rest of the application.
 */
public class FareConfig {
    // Singleton instance
    private static FareConfig instance;
    
    // Maps to store base fares and discounts
    private final Map<String, Double> baseFares;
    private final Map<String, Double> discounts;
    
    // Lock object for thread safety
    private static final Object LOCK = new Object();
    
    // Default values in case configuration is missing
    private static final double DEFAULT_CITY_FARE = 25.0;
    private static final double DEFAULT_INTERCITY_FARE = 100.0;
    private static final double DEFAULT_STUDENT_DISCOUNT = 0.2;
    private static final double DEFAULT_SENIOR_DISCOUNT = 0.15;
    private static final double DEFAULT_GROUP_DISCOUNT = 0.1;
    
    /**
     * Private constructor to prevent instantiation from outside
     */
    private FareConfig() {
        this.baseFares = new HashMap<>();
        this.discounts = new HashMap<>();
        
        // Set default values
        initializeDefaultValues();
    }
    
    /**
     * Get the singleton instance of FareConfig
     * @return The FareConfig instance
     */
    public static FareConfig getInstance() {
        if (instance == null) {
            synchronized (LOCK) {
                if (instance == null) {
                    instance = new FareConfig();
                }
            }
        }
        return instance;
    }
    
    /**
     * Initialize the configuration with values from web.xml
     * @param context ServletContext to access initialization parameters
     */
    public void initialize(ServletContext context) {
        synchronized (LOCK) {
            // Load base fares
            String cityFareStr = context.getInitParameter("base_fare_city");
            String intercityFareStr = context.getInitParameter("base_fare_intercity");
            
            // Load discount percentages
            String studentDiscountStr = context.getInitParameter("discount_student");
            String seniorDiscountStr = context.getInitParameter("discount_senior");
            String groupDiscountStr = context.getInitParameter("discount_group");
            
            try {
                // Parse and store base fares if available
                if (cityFareStr != null && !cityFareStr.isEmpty()) {
                    baseFares.put("CITY", Double.parseDouble(cityFareStr));
                }
                
                if (intercityFareStr != null && !intercityFareStr.isEmpty()) {
                    baseFares.put("INTER_CITY", Double.parseDouble(intercityFareStr));
                }
                
                // Parse and store discounts if available
                if (studentDiscountStr != null && !studentDiscountStr.isEmpty()) {
                    discounts.put("STUDENT", Double.parseDouble(studentDiscountStr));
                }
                
                if (seniorDiscountStr != null && !seniorDiscountStr.isEmpty()) {
                    discounts.put("SENIOR", Double.parseDouble(seniorDiscountStr));
                }
                
                if (groupDiscountStr != null && !groupDiscountStr.isEmpty()) {
                    discounts.put("GROUP", Double.parseDouble(groupDiscountStr));
                }
            } catch (NumberFormatException e) {
                // Log error
                System.err.println("Error parsing fare configuration: " + e.getMessage());
                // Fallback to default values
                initializeDefaultValues();
            }
        }
    }
    
    /**
     * Set default values for fares and discounts
     */
    private void initializeDefaultValues() {
        // Base fares
        baseFares.put("CITY", DEFAULT_CITY_FARE);
        baseFares.put("INTER_CITY", DEFAULT_INTERCITY_FARE);
        
        // Discounts
        discounts.put("STUDENT", DEFAULT_STUDENT_DISCOUNT);
        discounts.put("SENIOR", DEFAULT_SENIOR_DISCOUNT);
        discounts.put("GROUP", DEFAULT_GROUP_DISCOUNT);
    }
    
    /**
     * Get the base fare for a specific travel type
     * @param travelType The type of travel (CITY or INTER_CITY)
     * @return The base fare amount
     */
    public double getBaseFare(String travelType) {
        return baseFares.getOrDefault(travelType.toUpperCase(), DEFAULT_CITY_FARE);
    }
    
    /**
     * Get the discount percentage for a specific discount type
     * @param discountType The type of discount (STUDENT, SENIOR, GROUP)
     * @return The discount percentage (as a decimal, e.g., 0.2 for 20%)
     */
    public double getDiscount(String discountType) {
        return discounts.getOrDefault(discountType.toUpperCase(), 0.0);
    }
    
    /**
     * Calculate the fare after applying a discount
     * @param baseFare The base fare amount
     * @param discountType The type of discount to apply
     * @return The discounted fare amount
     */
    public double calculateDiscountedFare(double baseFare, String discountType) {
        if (discountType == null || discountType.isEmpty()) {
            return baseFare;
        }
        
        double discountRate = getDiscount(discountType);
        return baseFare * (1 - discountRate);
    }
    
    /**
     * Reset the singleton instance (mainly for testing purposes)
     */
    public static void reset() {
        synchronized (LOCK) {
            instance = null;
        }
    }
}
