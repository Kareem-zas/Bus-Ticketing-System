package com.lyvo.singleton;

import java.math.BigDecimal;
import com.lyvo.model.FareRules.TravelType;
import com.lyvo.model.FareRules.TicketType;
import com.lyvo.model.FareRules.UserCategory;

/**
 * Demonstration class showing how to use the FareConfig singleton.
 * This class is not meant to be deployed in production, it's just an example.
 */
public class FareConfigDemo {
    
    /**
     * Example usage of the FareConfig singleton.
     */
    public static void main(String[] args) {
        // Get the FareConfig instance
        FareConfig fareConfig = FareConfig.getInstance();
        
        // Get base fares for different travel types and ticket types
        BigDecimal cityOneTrip = fareConfig.getBaseFare(TravelType.CITY, TicketType.ONE_TRIP);
        BigDecimal interCityMonthly = fareConfig.getBaseFare(TravelType.INTER_CITY, TicketType.MONTHLY_PASS);
        
        System.out.println("City One Trip Base Fare: $" + cityOneTrip);
        System.out.println("Inter-City Monthly Pass Base Fare: $" + interCityMonthly);
        
        // Get discount percentages for different user categories
        int studentDiscount = fareConfig.getUserDiscount(UserCategory.STUDENT);
        int seniorDiscount = fareConfig.getUserDiscount(UserCategory.SENIOR);
        int eveningDiscount = fareConfig.getEveningDiscount();
        
        System.out.println("Student Discount: " + studentDiscount + "%");
        System.out.println("Senior Discount: " + seniorDiscount + "%");
        System.out.println("Evening Discount: " + eveningDiscount + "%");
        
        // Calculate a fare with discounts (example)
        BigDecimal baseFare = fareConfig.getBaseFare(TravelType.CITY, TicketType.ONE_TRIP);
        UserCategory userCategory = UserCategory.STUDENT;
        boolean isEveningTime = true;
        
        // Apply user category discount
        BigDecimal fareAfterUserDiscount = baseFare;
        int userDiscountPercent = fareConfig.getUserDiscount(userCategory);
        if (userDiscountPercent > 0) {
            BigDecimal discountAmount = baseFare.multiply(new BigDecimal(userDiscountPercent).divide(new BigDecimal(100)));
            fareAfterUserDiscount = baseFare.subtract(discountAmount);
        }
        
        // Apply evening discount for one-trip tickets
        BigDecimal finalFare = fareAfterUserDiscount;
        if (isEveningTime) {
            int eveningDiscountPercent = fareConfig.getEveningDiscount();
            if (eveningDiscountPercent > 0) {
                BigDecimal discountAmount = baseFare.multiply(new BigDecimal(eveningDiscountPercent).divide(new BigDecimal(100)));
                finalFare = fareAfterUserDiscount.subtract(discountAmount);
            }
        }
        
        System.out.println("Original Fare: $" + baseFare);
        System.out.println("After User Discount: $" + fareAfterUserDiscount);
        System.out.println("Final Fare (with Evening Discount if applicable): $" + finalFare);
        
        // Example of updating fare values at runtime (admin functionality)
        fareConfig.updateBaseFare(TravelType.CITY, TicketType.ONE_TRIP, new BigDecimal("3.00"));
        fareConfig.updateUserDiscount(UserCategory.STUDENT, 25);
        fareConfig.updateEveningDiscount(20);
        
        System.out.println("After updates:");
        System.out.println("City One Trip Base Fare: $" + fareConfig.getBaseFare(TravelType.CITY, TicketType.ONE_TRIP));
        System.out.println("Student Discount: " + fareConfig.getUserDiscount(UserCategory.STUDENT) + "%");
        System.out.println("Evening Discount: " + fareConfig.getEveningDiscount() + "%");
    }
}
