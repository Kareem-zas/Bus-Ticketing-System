package com.lyvo.factory;

import com.lyvo.model.Ticket;
import java.util.Date;

/**
 * Adapter class to convert between Factory Ticket objects and Model Ticket objects.
 * This allows us to use our Factory Pattern tickets with the existing database DAO.
 */
public class TicketAdapter {

    /**
     * Convert a factory Ticket to a model Ticket for database persistence.
     * 
     * @param factoryTicket The factory pattern ticket
     * @return A model Ticket that can be persisted to the database
     */
    public static Ticket toModelTicket(com.lyvo.factory.Ticket factoryTicket) {
        Ticket modelTicket = new Ticket();
        
        // Set the user and trip ID
        modelTicket.setUserId(factoryTicket.getUserId());
        modelTicket.setTripId(factoryTicket.getTripId());
        
        // Convert the ticket type and travel type to strings
        modelTicket.setTicketType(factoryTicket.getTicketType().getValue());
        modelTicket.setTravelType(factoryTicket.getTravelType().getValue());
        
        // Set the price
        modelTicket.setPrice(factoryTicket.getPrice());
        
        // Set the purchase time
        modelTicket.setPurchaseTime(factoryTicket.getPurchaseTime());
        
        return modelTicket;
    }
    
    /**
     * Create a new factory Ticket from user input data.
     * 
     * @param userId The ID of the user purchasing the ticket
     * @param tripId The ID of the trip the ticket is for
     * @param ticketType The type of ticket
     * @param travelType The travel type
     * @param price The price of the ticket
     * @param purchaseTime The time of purchase
     * @return A model Ticket that can be persisted to the database
     */
    public static Ticket createModelTicket(int userId, int tripId, String ticketType, 
            String travelType, java.math.BigDecimal price, Date purchaseTime) {
        
        Ticket modelTicket = new Ticket();
        modelTicket.setUserId(userId);
        modelTicket.setTripId(tripId);
        modelTicket.setTicketType(ticketType);
        modelTicket.setTravelType(travelType);
        modelTicket.setPrice(price);
        modelTicket.setPurchaseTime(purchaseTime);
        
        return modelTicket;
    }
}
