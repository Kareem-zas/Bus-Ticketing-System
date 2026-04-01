package com.lyvo.factory;

import java.util.Calendar;
import java.util.Date;
import com.lyvo.model.FareRules;

/**
 * Represents a weekly pass ticket in the Lyvo Bus Ticketing System.
 * Weekly passes are valid for 7 days from the purchase date.
 */
public class WeeklyPassTicket extends AbstractTicket {

    /**
     * Constructor for WeeklyPassTicket
     * 
     * @param userId The user ID of the ticket holder
     * @param fareRule The fare rule used to calculate the ticket price
     * @param isEveningTime Whether the ticket is purchased during evening time
     */
    public WeeklyPassTicket(int userId, FareRules fareRule, boolean isEveningTime) {
        super(userId, fareRule, isEveningTime);
    }

    /**
     * Sets the expiration time to 7 days from the purchase time
     */
    @Override
    protected void setExpirationTime() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(purchaseTime);
        calendar.add(Calendar.DAY_OF_MONTH, 7); // Valid for 7 days
        
        // Set to end of day (23:59:59)
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        
        this.expirationTime = calendar.getTime();
    }
    
    @Override
    public boolean validate(int tripId) {
        // Weekly pass can be used for multiple trips within its validity period
        Date currentTime = new Date();
        
        if (isValid(currentTime)) {
            this.tripId = tripId; // Update the last used trip
            return true;
        }
        
        return false;
    }
}
