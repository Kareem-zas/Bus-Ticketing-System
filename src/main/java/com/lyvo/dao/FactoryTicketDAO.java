package com.lyvo.dao;

import com.lyvo.factory.AbstractTicket;
import com.lyvo.factory.Ticket;
import com.lyvo.model.FareRules;
import com.lyvo.model.Trip;
import java.sql.Timestamp;
import java.util.Date;

/**
 * Data Access Object for Factory Pattern Ticket entities.
 * Handles database operations for factory tickets.
 */
public class FactoryTicketDAO {
    
    private final com.lyvo.dao.TicketDAO ticketDAO = new com.lyvo.dao.TicketDAO();
    
    /**
     * Save a factory ticket to the database using the existing TicketDAO
     * 
     * @param factoryTicket the factory ticket to save
     * @return the generated ticket ID or -1 if unsuccessful
     */
    public int saveTicket(Ticket factoryTicket) {
        com.lyvo.model.Ticket modelTicket = new com.lyvo.model.Ticket();
        
        // Map factory ticket properties to model ticket
        modelTicket.setUserId(factoryTicket.getUserId());
        modelTicket.setTripId(factoryTicket.getTripId());
        modelTicket.setTicketType(factoryTicket.getTicketType().getValue());
        modelTicket.setTravelType(factoryTicket.getTravelType().getValue());
        modelTicket.setPrice(factoryTicket.getPrice());
        
        // Set purchase time
        if (factoryTicket.getPurchaseTime() != null) {
            modelTicket.setPurchaseTime(factoryTicket.getPurchaseTime());
        } else {
            modelTicket.setPurchaseTime(new Date());
        }
        
        // Save using the existing DAO
        return ticketDAO.saveTicket(modelTicket);
    }
    
    /**
     * Load a factory ticket from the database based on ID
     * 
     * @param ticketId the ID of the ticket to retrieve
     * @param userId the ID of the user for validation
     * @return a factory Ticket object, or null if not found
     */
    public Ticket getFactoryTicket(int ticketId, int userId) {
        // Retrieve model ticket from database
        com.lyvo.model.Ticket modelTicket = ticketDAO.getTicketById(ticketId);
        
        if (modelTicket == null || modelTicket.getUserId() != userId) {
            return null;
        }
        
        // Convert to factory ticket
        // This would require reconstructing the appropriate ticket type
        // based on the model ticket's type and creating the necessary FareRules
        // In a real implementation, you would retrieve the fare rule from the database
        
        return null; // Implementation would depend on how fare rules are stored
    }
}
