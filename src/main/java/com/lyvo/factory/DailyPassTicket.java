package com.lyvo.factory;

import java.util.Calendar;
import java.util.Date;
import com.lyvo.model.FareRules;

/**
 * Concrete implementation of a daily pass ticket.
 * Daily passes are valid for unlimited trips within a single day.
 */
public class DailyPassTicket extends AbstractTicket {

    /**
     * Constructor for a daily pass ticket.
     * 
     * @param userId The user ID of the ticket holder
     * @param fareRule The fare rule used to calculate the ticket price
     * @param isEveningTime Whether the ticket is purchased during evening time
     */
    public DailyPassTicket(int userId, FareRules fareRule, boolean isEveningTime) {
        super(userId, fareRule, isEveningTime);
    }

    @Override
    protected void setExpirationTime() {
        // Daily passes expire at midnight of the day they were purchased
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(purchaseTime);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        this.expirationTime = calendar.getTime();
    }

    @Override
    public boolean validate(int tripId) {
        // Daily passes can be used for multiple trips as long as they're valid
        Date currentTime = new Date();
        if (!isValid(currentTime)) {
            return false;
        }
        
        // Update the last trip ID but don't mark as fully validated
        this.tripId = tripId;
        return true;
    }
}
