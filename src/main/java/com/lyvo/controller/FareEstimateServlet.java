package com.lyvo.controller;

import com.lyvo.model.FareRules.TicketType;
import com.lyvo.model.FareRules.TravelType;
import com.lyvo.model.FareRules.UserCategory;
import com.lyvo.singleton.FareConfig;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Simple servlet for fare estimation in the Lyvo Bus Ticketing System.
 * This is a simplified version for a small university project.
 */
@WebServlet("/fares/estimate")
public class FareEstimateServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    
    // Time after which evening discount applies (19:00 or 7:00 PM)
    private static final LocalTime EVENING_TIME_START = LocalTime.of(19, 0);
    
    // FareConfig singleton instance
    private final FareConfig fareConfig = FareConfig.getInstance();
    
    /**
     * Handles GET requests to display the fare estimation form.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Forward to the fare estimation form page
        request.getRequestDispatcher("/WEB-INF/views/fareEstimate.jsp")
               .forward(request, response);
    }
    
    /**
     * Handles POST requests to calculate fare based on form input.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        try {
            // Get and validate form parameters
            String travelTypeStr = request.getParameter("travelType");
            String ticketTypeStr = request.getParameter("ticketType");
            String userCategoryStr = request.getParameter("userCategory");
            String travelTimeStr = request.getParameter("travelTime");
            
            if (travelTypeStr == null || ticketTypeStr == null || userCategoryStr == null) {
                showError(request, response, "Please fill in all required fields");
                return;
            }
            
            // Parse travel type
            TravelType travelType;
            TicketType ticketType;
            UserCategory userCategory;
            boolean isEveningTime = false;
            
            try {
                // Normalize and parse enums
                travelType = parseAndNormalizeTravelType(travelTypeStr);
                ticketType = parseAndNormalizeTicketType(ticketTypeStr);
                userCategory = parseAndNormalizeUserCategory(userCategoryStr);
                
                // Parse travel time for evening discount if provided
                if (travelTimeStr != null && !travelTimeStr.isEmpty()) {
                    isEveningTime = parseTimeForEveningDiscount(travelTimeStr);
                }
                
                // Calculate fare with hard-coded demo values (simplified for university project)
                calculateAndDisplayFare(request, response, travelType, ticketType, userCategory, isEveningTime);
                
            } catch (IllegalArgumentException e) {
                showError(request, response, "Invalid input: " + e.getMessage());
            } catch (DateTimeParseException e) {
                showError(request, response, "Invalid time format. Please use HH:MM format.");
            }
            
        } catch (Exception e) {
            showError(request, response, "An error occurred: " + e.getMessage());
        }
    }
    
    /**
     * Parse and normalize travel type string to enum
     */
    private TravelType parseAndNormalizeTravelType(String travelTypeStr) {
        String normalized = travelTypeStr.replace("-", "_").toLowerCase();
        try {
            return TravelType.fromString(normalized);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid travel type: " + travelTypeStr);
        }
    }
    
    /**
     * Parse and normalize ticket type string to enum
     */
    private TicketType parseAndNormalizeTicketType(String ticketTypeStr) {
        String normalized = ticketTypeStr.replace("-", "_").replace(" ", "_").toLowerCase();
        try {
            return TicketType.fromString(normalized);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid ticket type: " + ticketTypeStr);
        }
    }
    
    /**
     * Parse and normalize user category string to enum
     */
    private UserCategory parseAndNormalizeUserCategory(String userCategoryStr) {
        String normalized = userCategoryStr.toLowerCase();
        try {
            return UserCategory.fromString(normalized);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid user category: " + userCategoryStr);
        }
    }
    
    /**
     * Parse time string and check if it's evening time
     */
    private boolean parseTimeForEveningDiscount(String timeStr) throws DateTimeParseException {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        LocalTime travelTime = LocalTime.parse(timeStr, formatter);
        return !travelTime.isBefore(EVENING_TIME_START);
    }
    
    /**
     * Display error and forward back to form
     */
    private void showError(HttpServletRequest request, HttpServletResponse response, String errorMessage) 
            throws ServletException, IOException {
        request.setAttribute("error", errorMessage);
        request.getRequestDispatcher("/WEB-INF/views/fareEstimate.jsp").forward(request, response);
    }

    /**
     * Calculate fare and display results
     */
    private void calculateAndDisplayFare(
            HttpServletRequest request, 
            HttpServletResponse response,
            TravelType travelType, 
            TicketType ticketType,
            UserCategory userCategory, 
            boolean isEveningTime) throws ServletException, IOException {
        
        // Get base fare based on travel and ticket type
        BigDecimal baseFare = getBaseFare(travelType, ticketType);
        
        // Calculate discounts
        int userDiscountPercent = getUserDiscount(userCategory);
        int eveningDiscountPercent = getEveningDiscount(isEveningTime, ticketType);
        
        // Calculate final fare
        BigDecimal estimatedFare = calculateFinalFare(baseFare, userDiscountPercent, eveningDiscountPercent);
        
        // Set attributes for JSP
        request.setAttribute("baseFare", baseFare);
        request.setAttribute("estimatedFare", estimatedFare);
        
        if (userDiscountPercent > 0) {
            request.setAttribute("userDiscount", userDiscountPercent);
        }
        
        if (eveningDiscountPercent > 0) {
            request.setAttribute("eveningDiscount", eveningDiscountPercent);
        }
        
        // Forward to the JSP
        request.getRequestDispatcher("/WEB-INF/views/fareEstimate.jsp").forward(request, response);
    }
    
    /**
     * Get base fare based on travel and ticket type using the FareConfig singleton
     */
    private BigDecimal getBaseFare(TravelType travelType, TicketType ticketType) {
        // Get the base fare from the FareConfig singleton
        return fareConfig.getBaseFare(travelType, ticketType);
        }
    
    
    /**
     * Get user discount percentage based on user category using the FareConfig singleton
     */
    private int getUserDiscount(UserCategory userCategory) {
        // Get the user discount from the FareConfig singleton
        return fareConfig.getUserDiscount(userCategory);
    }
    
    /**
     * Get evening discount percentage (only for one-trip tickets in the evening)
     */
    private int getEveningDiscount(boolean isEveningTime, TicketType ticketType) {
        return (isEveningTime && ticketType == TicketType.ONE_TRIP) ? 15 : 0;
    }
    
    /**
     * Calculate the final fare with all applicable discounts
     */
    private BigDecimal calculateFinalFare(BigDecimal baseFare, int userDiscountPercent, int eveningDiscountPercent) {
        BigDecimal fare = baseFare;
        
        // Apply user category discount
        if (userDiscountPercent > 0) {
            BigDecimal discountAmount = baseFare.multiply(BigDecimal.valueOf(userDiscountPercent / 100.0));
            fare = fare.subtract(discountAmount);
        }
        
        // Apply evening discount if applicable
        if (eveningDiscountPercent > 0) {
            BigDecimal discountAmount = baseFare.multiply(BigDecimal.valueOf(eveningDiscountPercent / 100.0));
            fare = fare.subtract(discountAmount);
        }
        
        return fare;
    }
}
