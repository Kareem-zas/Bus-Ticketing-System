package com.lyvo.singleton;

import com.lyvo.dao.FareRulesDAO;
import com.lyvo.model.FareRules;
import com.lyvo.model.FareRules.TravelType;
import com.lyvo.model.FareRules.TicketType;
import com.lyvo.model.FareRules.UserCategory;

import jakarta.servlet.ServletContext;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Singleton class to manage fare configurations.
 * Loads base fares and discount percentages from web.xml context parameters.
 * Provides a central point for accessing fare information throughout the application.
 */
public class FareConfig {
    
    private static final Logger LOGGER = Logger.getLogger(FareConfig.class.getName());
    private static FareConfig instance;
    
    // Maps to store fare configuration
    private final Map<String, BigDecimal> baseFares = new HashMap<>();
    private final Map<String, Integer> userDiscounts = new HashMap<>();
    private final Map<String, Integer> eveningDiscounts = new HashMap<>();
    
    // Default values in case configuration is not found
    private static final BigDecimal DEFAULT_CITY_ONE_TRIP_FARE = new BigDecimal("2.50");
    private static final BigDecimal DEFAULT_CITY_DAILY_FARE = new BigDecimal("8.00");
    private static final BigDecimal DEFAULT_CITY_WEEKLY_FARE = new BigDecimal("30.00");
    private static final BigDecimal DEFAULT_CITY_MONTHLY_FARE = new BigDecimal("100.00");
    private static final BigDecimal DEFAULT_INTER_CITY_ONE_TRIP_FARE = new BigDecimal("5.00");
    private static final BigDecimal DEFAULT_INTER_CITY_DAILY_FARE = new BigDecimal("15.00");
    private static final BigDecimal DEFAULT_INTER_CITY_WEEKLY_FARE = new BigDecimal("60.00");
    private static final BigDecimal DEFAULT_INTER_CITY_MONTHLY_FARE = new BigDecimal("200.00");
    
    private static final int DEFAULT_STUDENT_DISCOUNT = 20;
    private static final int DEFAULT_SENIOR_DISCOUNT = 30;
    private static final int DEFAULT_EVENING_DISCOUNT = 15;
    
    /**
     * Private constructor to prevent instantiation from outside.
     * The constructor loads default values for fares and discounts.
     */
    private FareConfig() {
        // Load default values
        loadDefaultValues();
    }
    
    /**
     * Returns the singleton instance of FareConfig.
     * If the instance doesn't exist, it creates a new one.
     *
     * @return The singleton instance
     */
    public static synchronized FareConfig getInstance() {
        if (instance == null) {
            instance = new FareConfig();
        }
        return instance;
    }
    
    /**
     * Initializes the FareConfig with values from the ServletContext.
     * This method should be called during application startup.
     *
     * @param servletContext The servlet context containing context parameters
     */
    public void initialize(ServletContext servletContext) {
        LOGGER.info("Initializing fare configuration from web.xml");
        
        try {
            // Load base fares from context parameters
            loadBaseFares(servletContext);
            
            // Load discount percentages from context parameters
            loadDiscounts(servletContext);
            
            LOGGER.info("Fare configuration loaded successfully");
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error loading fare configuration. Using default values.", e);
        }
    }
    
    /**
     * Loads base fares from servlet context parameters.
     * 
     * @param context The servlet context
     */
    private void loadBaseFares(ServletContext context) {
        // City One Trip
        String cityOneTrip = context.getInitParameter("fare.city.one_trip");
        if (cityOneTrip != null && !cityOneTrip.isEmpty()) {
            baseFares.put("CITY_ONE_TRIP", new BigDecimal(cityOneTrip));
        }
        
        // City Daily Pass
        String cityDaily = context.getInitParameter("fare.city.daily_pass");
        if (cityDaily != null && !cityDaily.isEmpty()) {
            baseFares.put("CITY_DAILY_PASS", new BigDecimal(cityDaily));
        }
        
        // City Weekly Pass
        String cityWeekly = context.getInitParameter("fare.city.weekly_pass");
        if (cityWeekly != null && !cityWeekly.isEmpty()) {
            baseFares.put("CITY_WEEKLY_PASS", new BigDecimal(cityWeekly));
        }
        
        // City Monthly Pass
        String cityMonthly = context.getInitParameter("fare.city.monthly_pass");
        if (cityMonthly != null && !cityMonthly.isEmpty()) {
            baseFares.put("CITY_MONTHLY_PASS", new BigDecimal(cityMonthly));
        }
        
        // Inter-City One Trip
        String interCityOneTrip = context.getInitParameter("fare.inter_city.one_trip");
        if (interCityOneTrip != null && !interCityOneTrip.isEmpty()) {
            baseFares.put("INTER_CITY_ONE_TRIP", new BigDecimal(interCityOneTrip));
        }
        
        // Inter-City Daily Pass
        String interCityDaily = context.getInitParameter("fare.inter_city.daily_pass");
        if (interCityDaily != null && !interCityDaily.isEmpty()) {
            baseFares.put("INTER_CITY_DAILY_PASS", new BigDecimal(interCityDaily));
        }
        
        // Inter-City Weekly Pass
        String interCityWeekly = context.getInitParameter("fare.inter_city.weekly_pass");
        if (interCityWeekly != null && !interCityWeekly.isEmpty()) {
            baseFares.put("INTER_CITY_WEEKLY_PASS", new BigDecimal(interCityWeekly));
        }
        
        // Inter-City Monthly Pass
        String interCityMonthly = context.getInitParameter("fare.inter_city.monthly_pass");
        if (interCityMonthly != null && !interCityMonthly.isEmpty()) {
            baseFares.put("INTER_CITY_MONTHLY_PASS", new BigDecimal(interCityMonthly));
        }
    }
    
    /**
     * Loads discount percentages from servlet context parameters.
     * 
     * @param context The servlet context
     */
    private void loadDiscounts(ServletContext context) {
        // Student discount
        String studentDiscount = context.getInitParameter("discount.student");
        if (studentDiscount != null && !studentDiscount.isEmpty()) {
            userDiscounts.put("STUDENT", Integer.parseInt(studentDiscount));
        }
        
        // Senior discount
        String seniorDiscount = context.getInitParameter("discount.senior");
        if (seniorDiscount != null && !seniorDiscount.isEmpty()) {
            userDiscounts.put("SENIOR", Integer.parseInt(seniorDiscount));
        }
        
        // Evening discount
        String eveningDiscount = context.getInitParameter("discount.evening");
        if (eveningDiscount != null && !eveningDiscount.isEmpty()) {
            eveningDiscounts.put("EVENING", Integer.parseInt(eveningDiscount));
        }
    }
    
    /**
     * Loads default values for fares and discounts.
     */
    private void loadDefaultValues() {
        // Default base fares for City travel
        baseFares.put("CITY_ONE_TRIP", DEFAULT_CITY_ONE_TRIP_FARE);
        baseFares.put("CITY_DAILY_PASS", DEFAULT_CITY_DAILY_FARE);
        baseFares.put("CITY_WEEKLY_PASS", DEFAULT_CITY_WEEKLY_FARE);
        baseFares.put("CITY_MONTHLY_PASS", DEFAULT_CITY_MONTHLY_FARE);
        
        // Default base fares for Inter-City travel
        baseFares.put("INTER_CITY_ONE_TRIP", DEFAULT_INTER_CITY_ONE_TRIP_FARE);
        baseFares.put("INTER_CITY_DAILY_PASS", DEFAULT_INTER_CITY_DAILY_FARE);
        baseFares.put("INTER_CITY_WEEKLY_PASS", DEFAULT_INTER_CITY_WEEKLY_FARE);
        baseFares.put("INTER_CITY_MONTHLY_PASS", DEFAULT_INTER_CITY_MONTHLY_FARE);
        
        // Default discount percentages
        userDiscounts.put("STUDENT", DEFAULT_STUDENT_DISCOUNT);
        userDiscounts.put("SENIOR", DEFAULT_SENIOR_DISCOUNT);
        eveningDiscounts.put("EVENING", DEFAULT_EVENING_DISCOUNT);
    }
    
    /**
     * Loads fare configuration from the database.
     * This method should be called during application startup.
     */
    public void loadFromDatabase() {
        LOGGER.info("Loading fare configuration from database");
        
        try {
            FareRulesDAO fareRulesDAO = new FareRulesDAO();
            List<FareRules> allFareRules = fareRulesDAO.getAllFareRules();
            
            // First clear existing configuration
            baseFares.clear();
            userDiscounts.clear();
            eveningDiscounts.clear();
            
            // Load defaults as a fallback
            loadDefaultValues();
            
            // If database has fare rules, use them instead
            if (allFareRules != null && !allFareRules.isEmpty()) {
                for (FareRules rule : allFareRules) {
                    String fareKey = rule.getTravelType().name() + "_" + rule.getTicketType().name();
                    baseFares.put(fareKey, rule.getBaseFare());
                    
                    // If user category is not regular, store its discount
                    if (rule.getUserCategory() != UserCategory.REGULAR) {
                        userDiscounts.put(rule.getUserCategory().name(), rule.getUserDiscountPercent());
                    }
                    
                    // Store evening discount - we only need to do this once since it's the same for all rules
                    if (rule.getEveningDiscountPercent() > 0 && !eveningDiscounts.containsKey("EVENING")) {
                        eveningDiscounts.put("EVENING", rule.getEveningDiscountPercent());
                    }
                }
                LOGGER.info("Loaded " + allFareRules.size() + " fare rules from database");
            } else {
                LOGGER.info("No fare rules found in database, using defaults");
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error loading fare configuration from database. Using default values.", e);
        }
    }
    
    /**
     * Gets the base fare for a specific travel type and ticket type.
     *
     * @param travelType The type of travel (CITY or INTER_CITY)
     * @param ticketType The type of ticket (ONE_TRIP, DAILY_PASS, WEEKLY_PASS, MONTHLY_PASS)
     * @return The base fare as a BigDecimal
     */
    public BigDecimal getBaseFare(TravelType travelType, TicketType ticketType) {
        String key = travelType.name() + "_" + ticketType.name();
        return baseFares.getOrDefault(key, DEFAULT_CITY_ONE_TRIP_FARE);
    }
    
    /**
     * Gets the discount percentage for a specific user category.
     *
     * @param userCategory The user category (REGULAR, STUDENT, SENIOR)
     * @return The discount percentage as an integer
     */
    public int getUserDiscount(UserCategory userCategory) {
        // Regular users have no discount
        if (userCategory == UserCategory.REGULAR) {
            return 0;
        }
        return userDiscounts.getOrDefault(userCategory.name(), 0);
    }
    
    /**
     * Gets the evening discount percentage.
     *
     * @return The evening discount percentage as an integer
     */
    public int getEveningDiscount() {
        return eveningDiscounts.getOrDefault("EVENING", DEFAULT_EVENING_DISCOUNT);
    }
    
    /**
     * Updates a base fare value.
     * This method is provided for administrative purposes to update fare values at runtime.
     *
     * @param travelType The type of travel
     * @param ticketType The type of ticket
     * @param fare The new fare amount
     * @return true if update was successful, false otherwise
     */
    public boolean updateBaseFare(TravelType travelType, TicketType ticketType, BigDecimal fare) {
        String key = travelType.name() + "_" + ticketType.name();
        try {
            FareRulesDAO fareRulesDAO = new FareRulesDAO();
            
            // Since regular user category is the baseline, we update it
            FareRules fareRule = fareRulesDAO.getFareRuleByCriteria(travelType, ticketType, UserCategory.REGULAR);
            
            // If the rule exists, update it
            if (fareRule != null) {
                fareRule.setBaseFare(fare);
                boolean updated = fareRulesDAO.updateFareRule(fareRule);
                if (updated) {
                    // Update the in-memory cache
                    baseFares.put(key, fare);
                    LOGGER.info("Updated base fare for " + key + " to " + fare);
                }
                return updated;
            } 
            // If it doesn't exist, create a new one
            else {
                FareRules newRule = new FareRules(
                    travelType, 
                    ticketType, 
                    fare, 
                    UserCategory.REGULAR, 
                    0,  // No discount for regular user
                    getEveningDiscount()
                );
                FareRules addedRule = fareRulesDAO.addFareRule(newRule);
                if (addedRule != null) {
                    // Update the in-memory cache
                    baseFares.put(key, fare);
                    LOGGER.info("Added new base fare for " + key + ": " + fare);
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating base fare in database", e);
            return false;
        }
    }
    
    /**
     * Updates a user discount value.
     * This method is provided for administrative purposes to update discount values at runtime.
     *
     * @param userCategory The user category
     * @param discountPercentage The new discount percentage
     * @return true if update was successful, false otherwise
     */
    public boolean updateUserDiscount(UserCategory userCategory, int discountPercentage) {
        if (userCategory == UserCategory.REGULAR) {
            // Regular users don't have discounts
            return false;
        }
        
        try {
            FareRulesDAO fareRulesDAO = new FareRulesDAO();
            
            // We need to update discount for all ticket types for this user category
            boolean allUpdated = true;
            
            // For each travel type and ticket type combination
            for (TravelType travelType : TravelType.values()) {
                for (TicketType ticketType : TicketType.values()) {
                    FareRules fareRule = fareRulesDAO.getFareRuleByCriteria(
                        travelType, ticketType, userCategory);
                    
                    if (fareRule != null) {
                        // Update existing rule
                        fareRule.setUserDiscountPercent(discountPercentage);
                        boolean updated = fareRulesDAO.updateFareRule(fareRule);
                        if (!updated) {
                            allUpdated = false;
                        }
                    } else {
                        // Get base fare from the regular user category
                        BigDecimal baseFare = getBaseFare(travelType, ticketType);
                        
                        // Create new rule for this user category
                        FareRules newRule = new FareRules(
                            travelType,
                            ticketType,
                            baseFare,
                            userCategory,
                            discountPercentage,
                            getEveningDiscount()
                        );
                        
                        FareRules addedRule = fareRulesDAO.addFareRule(newRule);
                        if (addedRule == null) {
                            allUpdated = false;
                        }
                    }
                }
            }
            
            // Update in-memory cache if all database updates were successful
            if (allUpdated) {
                userDiscounts.put(userCategory.name(), discountPercentage);
                LOGGER.info("Updated user discount for " + userCategory + " to " + discountPercentage + "%");
            }
            
            return allUpdated;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating user discount in database", e);
            return false;
        }
    }
    
    /**
     * Updates the evening discount value.
     * This method is provided for administrative purposes to update the evening discount at runtime.
     *
     * @param discountPercentage The new evening discount percentage
     * @return true if update was successful, false otherwise
     */
    public boolean updateEveningDiscount(int discountPercentage) {
        try {
            FareRulesDAO fareRulesDAO = new FareRulesDAO();
            
            // Update evening discount for all rules
            List<FareRules> allRules = fareRulesDAO.getAllFareRules();
            boolean allUpdated = true;
            
            for (FareRules rule : allRules) {
                rule.setEveningDiscountPercent(discountPercentage);
                boolean updated = fareRulesDAO.updateFareRule(rule);
                if (!updated) {
                    allUpdated = false;
                }
            }
            
            // Update in-memory cache if all database updates were successful
            if (allUpdated) {
                eveningDiscounts.put("EVENING", discountPercentage);
                LOGGER.info("Updated evening discount to " + discountPercentage + "%");
            }
            
            return allUpdated;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating evening discount in database", e);
            return false;
        }
    }
    
    /**
     * Reloads fare configuration from the database.
     * This method should be called after modifying fare rules in the database
     * to ensure the singleton has the most up-to-date values.
     */
    public void reloadFromDatabase() {
        LOGGER.info("Reloading fare configuration from database");
        
        try {
            FareRulesDAO fareRulesDAO = new FareRulesDAO();
            List<FareRules> allFareRules = fareRulesDAO.getAllFareRules();
            
            // Clear existing configuration
            baseFares.clear();
            userDiscounts.clear();
            eveningDiscounts.clear();
            
            // Load defaults as a fallback
            loadDefaultValues();
            
            // If database has fare rules, use them instead
            if (allFareRules != null && !allFareRules.isEmpty()) {
                for (FareRules rule : allFareRules) {
                    // Store base fare with composite key of travel type and ticket type
                    String fareKey = rule.getTravelType().name() + "_" + rule.getTicketType().name();
                    baseFares.put(fareKey, rule.getBaseFare());
                    
                    // If user category is not regular, store its discount
                    if (rule.getUserCategory() != UserCategory.REGULAR) {
                        userDiscounts.put(rule.getUserCategory().name(), rule.getUserDiscountPercent());
                    }
                    
                    // Store evening discount - we only need to do this once since it's the same for all rules
                    if (rule.getEveningDiscountPercent() > 0) {
                        eveningDiscounts.put("EVENING", rule.getEveningDiscountPercent());
                    }
                }
                LOGGER.info("Reloaded " + allFareRules.size() + " fare rules from database");
            } else {
                LOGGER.warning("No fare rules found in database during reload, using defaults");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error reloading fare configuration from database", e);
        }
    }
    
    /**
     * Gets a fare rule for the specified travel type, ticket type, and user category.
     * This method fetches the rule from the database or creates it from the cached configuration.
     *
     * @param travelType The travel type
     * @param ticketType The ticket type
     * @param userCategory The user category
     * @return The fare rule
     */
    public FareRules getFareRule(TravelType travelType, TicketType ticketType, UserCategory userCategory) {
        try {
            // First try to get from database
            FareRulesDAO fareRulesDAO = new FareRulesDAO();
            FareRules fareRule = fareRulesDAO.getFareRuleByCriteria(travelType, ticketType, userCategory);
            
            if (fareRule != null) {
                return fareRule;
            }
            
            // If not found in database, create a new rule based on cached values
            BigDecimal baseFare = getBaseFare(travelType, ticketType);
            int userDiscountPercent = getUserDiscount(userCategory);
            int eveningDiscountPercent = getEveningDiscount();
            
            // Create new rule
            FareRules newRule = new FareRules(
                travelType,
                ticketType,
                baseFare,
                userCategory,
                userDiscountPercent,
                eveningDiscountPercent
            );
            
            // Save to database for future use
            return fareRulesDAO.addFareRule(newRule);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting fare rule", e);
            
            // Create a fallback rule with default values
            return new FareRules(
                travelType,
                ticketType,
                getBaseFare(travelType, ticketType),
                userCategory,
                getUserDiscount(userCategory),
                getEveningDiscount()
            );
        }
    }
}
