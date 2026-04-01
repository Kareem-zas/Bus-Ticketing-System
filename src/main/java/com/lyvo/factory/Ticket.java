package com.lyvo.factory;

import java.math.BigDecimal;
import java.util.Date;
import com.lyvo.model.FareRules.TravelType;
import com.lyvo.model.FareRules.TicketType;
import com.lyvo.model.FareRules.UserCategory;

/**
 * Interface for all ticket types in the Lyvo Bus Ticketing System.
 * This is the product interface in the Factory Pattern.
 */
public interface Ticket {
    
    /**
     * Gets the unique ID of the ticket.
     * 
     * @return The ticket ID
     */
    int getId();
    
    /**
     * Gets the user ID of the ticket holder.
     * 
     * @return The user ID
     */
    int getUserId();
    
    /**
     * Gets the optional trip ID associated with this ticket.
     * 
     * @return The trip ID, or 0 if not applicable
     */
    int getTripId();
    
    /**
     * Gets the travel type of the ticket.
     * 
     * @return The travel type
     */
    TravelType getTravelType();
    
    /**
     * Gets the ticket type.
     * 
     * @return The ticket type
     */
    TicketType getTicketType();
    
    /**
     * Gets the user category of the ticket holder.
     * 
     * @return The user category
     */
    UserCategory getUserCategory();
    
    /**
     * Gets the price of the ticket after applying any applicable discounts.
     * 
     * @return The final price
     */
    BigDecimal getPrice();
    
    /**
     * Gets the base price of the ticket before any discounts.
     * 
     * @return The base price
     */
    BigDecimal getBasePrice();
    
    /**
     * Gets the time when the ticket was purchased.
     * 
     * @return The purchase time
     */
    Date getPurchaseTime();
    
    /**
     * Gets the expiration time of the ticket.
     * 
     * @return The expiration time
     */
    Date getExpirationTime();
    
    /**
     * Checks if the ticket is valid at the given time.
     * 
     * @param currentTime The time to check
     * @return true if the ticket is valid, false otherwise
     */
    boolean isValid(Date currentTime);
    
    /**
     * Validates the ticket for a trip.
     * 
     * @param tripId The ID of the trip
     * @return true if validation is successful, false otherwise
     */
    boolean validate(int tripId);
}
