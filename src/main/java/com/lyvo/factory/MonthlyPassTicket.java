package com.lyvo.factory;

import java.util.Calendar;
import java.util.Date;
import com.lyvo.model.FareRules;

/**
 * Represents a monthly pass ticket in the Lyvo Bus Ticketing System.
 * Monthly passes are valid for 30 days from the purchase date.
 */
public class MonthlyPassTicket extends AbstractTicket {

    /**
     * Constructor for MonthlyPassTicket
     * 
     * @param userId The user ID of the ticket holder
     * @param fareRule The fare rule used to calculate the ticket price
     * @param isEveningTime Whether the ticket is purchased during evening time
     */
    public MonthlyPassTicket(int userId, FareRules fareRule, boolean isEveningTime) {
        super(userId, fareRule, isEveningTime);
    }

    /**
     * Sets the expiration time to 30 days from the purchase time
     */
    @Override
    protected void setExpirationTime() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(purchaseTime);
        calendar.add(Calendar.DAY_OF_MONTH, 30); // Valid for 30 days
        
        // Set to end of day (23:59:59)
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        
        this.expirationTime = calendar.getTime();
    }
    
    @Override
    public boolean validate(int tripId) {
        // Monthly pass can be used for multiple trips within its validity period
        Date currentTime = new Date();
        
        if (isValid(currentTime)) {
            this.tripId = tripId; // Update the last used trip
            return true;
        }
        
        return false;
    }
}
