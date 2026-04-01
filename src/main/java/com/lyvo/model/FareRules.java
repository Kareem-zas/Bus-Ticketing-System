package com.lyvo.model;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Represents fare rules for different trip types and user categories in the Lyvo Bus Ticketing System.
 * Maps to the fare_rules table in the database.
 */
public class FareRules implements Serializable {
    
    private int id;
    private TravelType travelType;
    private TicketType ticketType;
    private BigDecimal baseFare;
    private UserCategory userCategory;
    private int userDiscountPercent;
    private int eveningDiscountPercent;
    
    /**
     * Travel types available in the system
     */
    public enum TravelType {
        CITY("city"),
        INTER_CITY("inter_city");
        
        private final String value;
        
        TravelType(String value) {
            this.value = value;
        }
        
        public String getValue() {
            return value;
        }
        
        public static TravelType fromString(String text) {
            for (TravelType type : TravelType.values()) {
                if (type.value.equalsIgnoreCase(text)) {
                    return type;
                }
            }
            throw new IllegalArgumentException("No travel type with value " + text + " found");
        }
    }
    
    /**
     * Ticket types available in the system
     */
    public enum TicketType {
        ONE_TRIP("one_trip"),
        DAILY_PASS("daily_pass"),
        WEEKLY_PASS("weekly_pass"),
        MONTHLY_PASS("monthly_pass");
        
        private final String value;
        
        TicketType(String value) {
            this.value = value;
        }
        
        public String getValue() {
            return value;
        }
        
        public static TicketType fromString(String text) {
            for (TicketType type : TicketType.values()) {
                if (type.value.equalsIgnoreCase(text)) {
                    return type;
                }
            }
            throw new IllegalArgumentException("No ticket type with value " + text + " found");
        }
    }
    
    /**
     * User categories for discount calculation
     */
    public enum UserCategory {
        REGULAR("regular"),
        STUDENT("student"),
        SENIOR("senior");
        
        private final String value;
        
        UserCategory(String value) {
            this.value = value;
        }
        
        public String getValue() {
            return value;
        }
        
        public static UserCategory fromString(String text) {
            for (UserCategory category : UserCategory.values()) {
                if (category.value.equalsIgnoreCase(text)) {
                    return category;
                }
            }
            throw new IllegalArgumentException("No user category with value " + text + " found");
        }
    }
    
    // Default constructor
    public FareRules() {
        this.userDiscountPercent = 0;
        this.eveningDiscountPercent = 0;
        this.userCategory = UserCategory.REGULAR;
    }
    
    // Constructor with all fields
    public FareRules(int id, TravelType travelType, TicketType ticketType, BigDecimal baseFare, 
                    UserCategory userCategory, int userDiscountPercent, int eveningDiscountPercent) {
        this.id = id;
        this.travelType = travelType;
        this.ticketType = ticketType;
        this.baseFare = baseFare;
        this.userCategory = userCategory;
        this.userDiscountPercent = userDiscountPercent;
        this.eveningDiscountPercent = eveningDiscountPercent;
    }
    
    // Constructor without id (for new fare rules)
    public FareRules(TravelType travelType, TicketType ticketType, BigDecimal baseFare, 
                    UserCategory userCategory, int userDiscountPercent, int eveningDiscountPercent) {
        this.travelType = travelType;
        this.ticketType = ticketType;
        this.baseFare = baseFare;
        this.userCategory = userCategory;
        this.userDiscountPercent = userDiscountPercent;
        this.eveningDiscountPercent = eveningDiscountPercent;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public TravelType getTravelType() {
        return travelType;
    }

    public void setTravelType(TravelType travelType) {
        this.travelType = travelType;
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

    public UserCategory getUserCategory() {
        return userCategory;
    }

    public void setUserCategory(UserCategory userCategory) {
        this.userCategory = userCategory;
    }

    public int getUserDiscountPercent() {
        return userDiscountPercent;
    }

    public void setUserDiscountPercent(int userDiscountPercent) {
        this.userDiscountPercent = userDiscountPercent;
    }

    public int getEveningDiscountPercent() {
        return eveningDiscountPercent;
    }

    public void setEveningDiscountPercent(int eveningDiscountPercent) {
        this.eveningDiscountPercent = eveningDiscountPercent;
    }
    
    /**
     * Calculate the total fare after applying all applicable discounts
     * @return the discounted fare
     */
    public BigDecimal calculateDiscountedFare(boolean isEveningTime) {
        BigDecimal totalFare = baseFare;
        
        // Apply user category discount
        if (userDiscountPercent > 0) {
            BigDecimal discountAmount = baseFare.multiply(BigDecimal.valueOf(userDiscountPercent / 100.0));
            totalFare = totalFare.subtract(discountAmount);
        }
        
        // Apply evening discount if applicable
        if (isEveningTime && eveningDiscountPercent > 0) {
            BigDecimal discountAmount = baseFare.multiply(BigDecimal.valueOf(eveningDiscountPercent / 100.0));
            totalFare = totalFare.subtract(discountAmount);
        }
        
        return totalFare;
    }
    
    /**
     * Calculate the total fare after applying user category discount only
     * @return the fare with user discount applied
     */
    public BigDecimal calculateUserDiscountedFare() {
        if (userDiscountPercent <= 0) {
            return baseFare;
        }
        
        BigDecimal discountAmount = baseFare.multiply(BigDecimal.valueOf(userDiscountPercent / 100.0));
        return baseFare.subtract(discountAmount);
    }
    
    @Override
    public String toString() {
        return "FareRules{" +
                "id=" + id +
                ", travelType=" + travelType +
                ", ticketType=" + ticketType +
                ", baseFare=" + baseFare +
                ", userCategory=" + userCategory +
                ", userDiscountPercent=" + userDiscountPercent +
                ", eveningDiscountPercent=" + eveningDiscountPercent +
                '}';
    }
}
