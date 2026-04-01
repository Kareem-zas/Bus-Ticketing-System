package com.lyvo.factory;

import java.util.Calendar;
import com.lyvo.model.FareRules;
import com.lyvo.model.FareRules.TicketType;
import com.lyvo.singleton.FareConfig;

/**
 * Factory class for creating different types of tickets.
 * Implements the Factory Pattern to create the appropriate ticket based on the ticket type.
 */
public class TicketFactory {

    /**
     * Creates a ticket of the specified type.
     * 
     * @param userId The user ID of the ticket holder
     * @param tripId The trip ID associated with the ticket (can be 0 for passes)
     * @param fareRule The fare rule to use for calculating the ticket price
     * @param ticketType The type of ticket to create
     * @return The created ticket
     * @throws IllegalArgumentException if an invalid ticket type is provided
     */
    public static Ticket createTicket(int userId, int tripId, FareRules fareRule, TicketType ticketType) {
        // Check if it's evening time (e.g., after 8 PM)
        boolean isEveningTime = isEveningTime();
        
        // Create the appropriate ticket based on the ticket type
        Ticket ticket;
        
        switch (ticketType) {
            case ONE_TRIP:
                ticket = new OneTripTicket(userId, fareRule, isEveningTime);
                break;
                
            case DAILY_PASS:
                ticket = new DailyPassTicket(userId, fareRule, isEveningTime);
                break;
                
            case WEEKLY_PASS:
                ticket = new WeeklyPassTicket(userId, fareRule, isEveningTime);
                break;
                
            case MONTHLY_PASS:
                ticket = new MonthlyPassTicket(userId, fareRule, isEveningTime);
                break;
                
            default:
                throw new IllegalArgumentException("Unsupported ticket type: " + ticketType);
        }
        
        // Set the trip ID if provided
        if (tripId > 0) {
            ((AbstractTicket) ticket).setTripId(tripId);
        }
        
        return ticket;
    }
    
    /**
     * Determines if the current time is considered "evening" for fare calculation purposes.
     * 
     * @return true if it's evening time, false otherwise
     */
    private static boolean isEveningTime() {
        Calendar cal = Calendar.getInstance();
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        
        // Consider evening time as 8 PM to 5 AM
        return hour >= 20 || hour < 5;
    }
    
    /**
     * Gets the fare rule for the specified parameters.
     * 
     * @param travelType The travel type
     * @param ticketType The ticket type
     * @param userCategory The user category
     * @return The corresponding fare rule
     */
    public static FareRules getFareRule(FareRules.TravelType travelType, 
                                       FareRules.TicketType ticketType,
                                       FareRules.UserCategory userCategory) {
        
        // Get the fare configuration from the singleton
        FareConfig fareConfig = FareConfig.getInstance();
        
        // Retrieve the fare rule based on the parameters
        return fareConfig.getFareRule(travelType, ticketType, userCategory);
    }
}
