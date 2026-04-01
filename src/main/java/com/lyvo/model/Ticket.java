package com.lyvo.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Represents a bus ticket in the Lyvo Bus Ticketing System.
 * Maps to the tickets table in the database.
 */
public class Ticket implements Serializable {
    
    private int ticketId;
    private int userId;
    private int tripId;
    private String ticketType;
    private String travelType;
    private BigDecimal price;
    private Date purchaseTime;
    
    // Reference to trip for display purposes (not stored in DB)
    private Trip trip;
    
    /**
     * Default constructor
     */
    public Ticket() {
        // Default constructor
    }
    
    /**
     * Constructor with essential fields
     */
    public Ticket(int userId, int tripId, String ticketType, String travelType, BigDecimal price) {
        this.userId = userId;
        this.tripId = tripId;
        this.ticketType = ticketType;
        this.travelType = travelType;
        this.price = price;
        this.purchaseTime = new Date(); // Current time
    }
    
    /**
     * Constructor with all fields
     */
    public Ticket(int ticketId, int userId, int tripId, String ticketType, String travelType, 
                 BigDecimal price, Date purchaseTime) {
        this.ticketId = ticketId;
        this.userId = userId;
        this.tripId = tripId;
        this.ticketType = ticketType;
        this.travelType = travelType;
        this.price = price;
        this.purchaseTime = purchaseTime;
    }
    
    // Getters and Setters
    
    public int getTicketId() {
        return ticketId;
    }
    
    public void setTicketId(int ticketId) {
        this.ticketId = ticketId;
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
    
    public String getTicketType() {
        return ticketType;
    }
    
    public void setTicketType(String ticketType) {
        this.ticketType = ticketType;
    }
    
    public String getTravelType() {
        return travelType;
    }
    
    public void setTravelType(String travelType) {
        this.travelType = travelType;
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    public Date getPurchaseTime() {
        return purchaseTime;
    }
    
    public void setPurchaseTime(Date purchaseTime) {
        this.purchaseTime = purchaseTime;
    }
    
    public Trip getTrip() {
        return trip;
    }
    
    public void setTrip(Trip trip) {
        this.trip = trip;
    }
    
    @Override
    public String toString() {
        return "Ticket{" +
                "ticketId=" + ticketId +
                ", userId=" + userId +
                ", tripId=" + tripId +
                ", ticketType='" + ticketType + '\'' +
                ", travelType='" + travelType + '\'' +
                ", price=" + price +
                ", purchaseTime=" + purchaseTime +
                '}';
    }
}
