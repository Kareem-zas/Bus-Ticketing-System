package com.lyvo.factory;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import com.lyvo.model.FareRules;

/**
 * Concrete implementation of a one-trip ticket.
 * One-trip tickets are valid for a single trip and expire after use.
 */
public class OneTripTicket extends AbstractTicket {

    /**
     * Constructor for a one-trip ticket.
     * 
     * @param userId The user ID of the ticket holder
     * @param fareRule The fare rule used to calculate the ticket price
     * @param isEveningTime Whether the ticket is purchased during evening time
     */
    public OneTripTicket(int userId, FareRules fareRule, boolean isEveningTime) {
        super(userId, fareRule, isEveningTime);
    }

    @Override
    protected void setExpirationTime() {
        // One-trip tickets are valid for 24 hours from purchase time
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(purchaseTime);
        calendar.add(Calendar.HOUR, 24);
        this.expirationTime = calendar.getTime();
    }

    @Override
    public boolean validate(int tripId) {
        // One-trip tickets can only be validated once
        if (this.isValidated) {
            return false;
        }
        
        return super.validate(tripId);
    }
}
