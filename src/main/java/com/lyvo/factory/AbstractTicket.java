package com.lyvo.factory;

import java.math.BigDecimal;
import java.util.Date;
import com.lyvo.model.FareRules;
import com.lyvo.model.FareRules.TravelType;
import com.lyvo.model.FareRules.TicketType;
import com.lyvo.model.FareRules.UserCategory;

/**
 * Abstract base class for all ticket types.
 * Implements common functionality that all ticket types share.
 */
public abstract class AbstractTicket implements Ticket {
    
    protected int id;
    protected int userId;
    protected int tripId;
    protected TravelType travelType;
    protected TicketType ticketType;
    protected UserCategory userCategory;
    protected BigDecimal basePrice;
    protected BigDecimal finalPrice;
    protected Date purchaseTime;
    protected Date expirationTime;
    protected FareRules fareRule;
    protected boolean isValidated;

    /**
     * Constructor for AbstractTicket
     * 
     * @param userId The user ID of the ticket holder
     * @param fareRule The fare rule used to calculate the ticket price
     * @param isEveningTime Whether the ticket is purchased during evening time
     */
    public AbstractTicket(int userId, FareRules fareRule, boolean isEveningTime) {
        this.userId = userId;
        this.fareRule = fareRule;
        this.travelType = fareRule.getTravelType();
        this.ticketType = fareRule.getTicketType();
        this.userCategory = fareRule.getUserCategory();
        this.basePrice = fareRule.getBaseFare();
        this.purchaseTime = new Date(); // Current time
        this.isValidated = false;
        
        // Calculate the final price using the appropriate strategy
        calculateFinalPrice(isEveningTime);
        
        // Set the expiration time based on the ticket type
        setExpirationTime();
    }
    
    /**
     * Calculate the final price of the ticket.
     * This will use the appropriate strategy based on ticket type.
     * 
     * @param isEveningTime Whether the ticket is purchased during evening time
     */
    protected void calculateFinalPrice(boolean isEveningTime) {
        // Use the strategy pattern to calculate final fare
        this.finalPrice = fareRule.calculateDiscountedFare(isEveningTime);
    }
    
    /**
     * Set the expiration time of the ticket based on its type.
     * This is implemented by concrete subclasses.
     */
    protected abstract void setExpirationTime();

    @Override
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }

    @Override
    public int getUserId() {
        return userId;
    }

    @Override
    public int getTripId() {
        return tripId;
    }
    
    public void setTripId(int tripId) {
        this.tripId = tripId;
    }

    @Override
    public TravelType getTravelType() {
        return travelType;
    }

    @Override
    public TicketType getTicketType() {
        return ticketType;
    }

    @Override
    public UserCategory getUserCategory() {
        return userCategory;
    }

    @Override
    public BigDecimal getPrice() {
        return finalPrice;
    }

    @Override
    public BigDecimal getBasePrice() {
        return basePrice;
    }

    @Override
    public Date getPurchaseTime() {
        return purchaseTime;
    }

    @Override
    public Date getExpirationTime() {
        return expirationTime;
    }

    @Override
    public boolean isValid(Date currentTime) {
        // A ticket is valid if the current time is before its expiration time
        return !currentTime.after(expirationTime);
    }

    @Override
    public boolean validate(int tripId) {
        // For one-trip tickets, we can only validate once
        // For passes, we can validate multiple times within their validity period
        if (this.ticketType == TicketType.ONE_TRIP && this.isValidated) {
            return false; // One-trip tickets can only be validated once
        }
        
        this.isValidated = true;
        this.tripId = tripId;
        return true;
    }
}
