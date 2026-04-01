package com.lyvo.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Represents a ticket purchase in the Lyvo Bus Ticketing System.
 * Maps to the ticket_purchases table in the database.
 */
public class TicketPurchase implements Serializable {
    
    private int purchaseId;
    private int userId;
    private int tripId;
    private TicketType ticketType;
    private BigDecimal baseFare;
    private BigDecimal totalFare;
    private Date purchaseDate;
    
    // Reference to related entities (not stored in DB directly)
    private Trip trip;
    
    /**
     * Enum representing ticket types in the system
     */
    public enum TicketType {
        ONE_TRIP("One-Trip"),
        DAILY_PASS("Daily Pass"),
        WEEKLY_PASS("Weekly Pass"),
        MONTHLY_PASS("Monthly Pass");
        
        private final String displayValue;
        
        TicketType(String displayValue) {
            this.displayValue = displayValue;
        }
        
        public String getDisplayValue() {
            return displayValue;
        }
        
        public static TicketType fromString(String text) {
            for (TicketType type : TicketType.values()) {
                if (type.displayValue.equalsIgnoreCase(text)) {
                    return type;
                }
            }
            throw new IllegalArgumentException("Unknown ticket type: " + text);
        }
    }
    
    /**
     * Default constructor
     */
    public TicketPurchase() {
        // Default constructor
    }
    
    /**
     * Constructor with essential fields
     */
    public TicketPurchase(int userId, int tripId, TicketType ticketType, BigDecimal baseFare, BigDecimal totalFare) {
        this.userId = userId;
        this.tripId = tripId;
        this.ticketType = ticketType;
        this.baseFare = baseFare;
        this.totalFare = totalFare;
        this.purchaseDate = new Date(); // Current time
    }
    
    /**
     * Constructor with all fields
     */
    public TicketPurchase(int purchaseId, int userId, int tripId, TicketType ticketType,
                        BigDecimal baseFare, BigDecimal totalFare, Date purchaseDate) {
        this.purchaseId = purchaseId;
        this.userId = userId;
        this.tripId = tripId;
        this.ticketType = ticketType;
        this.baseFare = baseFare;
        this.totalFare = totalFare;
        this.purchaseDate = purchaseDate;
    }
    
    // Getters and Setters
    
    public int getPurchaseId() {
        return purchaseId;
    }
    
    public void setPurchaseId(int purchaseId) {
        this.purchaseId = purchaseId;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public int getTripId() {
        return tripId;
    }
    
    public void setTripId(int tripId) {
        this.tripId = tripId;
    }
    
    public TicketType getTicketType() {
        return ticketType;
    }
    
    public void setTicketType(TicketType ticketType) {
        this.ticketType = ticketType;
    }
    
    public BigDecimal getBaseFare() {
        return baseFare;
    }
    
    public void setBaseFare(BigDecimal baseFare) {
        this.baseFare = baseFare;
    }
    
    public BigDecimal getTotalFare() {
        return totalFare;
    }
    
    public void setTotalFare(BigDecimal totalFare) {
        this.totalFare = totalFare;
    }
    
    public Date getPurchaseDate() {
        return purchaseDate;
    }
    
    public void setPurchaseDate(Date purchaseDate) {
        this.purchaseDate = purchaseDate;
    }
    
    public Trip getTrip() {
        return trip;
    }
    
    public void setTrip(Trip trip) {
        this.trip = trip;
    }
    
    @Override
    public String toString() {
        return "TicketPurchase{" +
                "purchaseId=" + purchaseId +
                ", userId=" + userId +
                ", tripId=" + tripId +
                ", ticketType=" + ticketType +
                ", baseFare=" + baseFare +
                ", totalFare=" + totalFare +
                ", purchaseDate=" + purchaseDate +
                '}';
    }
}
