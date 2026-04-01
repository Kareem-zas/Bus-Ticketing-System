package com.lyvo.controller;

import com.lyvo.dao.TripDAO;
import com.lyvo.model.Trip;
import com.lyvo.model.FareRules;
import com.lyvo.factory.TicketFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Servlet implementation class TripDetailsServlet.
 * Handles requests for viewing detailed trip information and booking.
 */
@WebServlet("/trips/details")
public class TripDetailsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final TripDAO tripDAO = new TripDAO();
    
    /**
     * Handles GET requests to display trip details.
     */
    /**
     * Converts Trip.TravelType to FareRules.TravelType
     * 
     * @param tripTravelType The Trip.TravelType to convert
     * @return The equivalent FareRules.TravelType
     */
    private FareRules.TravelType convertTravelType(Trip.TravelType tripTravelType) {
        if (tripTravelType == Trip.TravelType.CITY) {
            return FareRules.TravelType.CITY;
        } else {
            return FareRules.TravelType.INTER_CITY;
        }
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Get the trip ID from request parameter
        String tripIdStr = request.getParameter("tripId");
        String ticketTypeStr = request.getParameter("ticketType");
        
        // Validate tripId parameter
        if (tripIdStr == null || tripIdStr.trim().isEmpty()) {
            request.setAttribute("error", "Trip ID is required");
            request.getRequestDispatcher("/trips/search").forward(request, response);
            return;
        }
        
        try {
            int tripId = Integer.parseInt(tripIdStr);
            
            // Get the trip details from database
            Trip trip = tripDAO.getTripById(tripId);
            
            // Check if trip exists
            if (trip == null) {
                request.setAttribute("error", "Trip not found");
                request.getRequestDispatcher("/trips/search").forward(request, response);
                return;
            }
            
            // Check if the trip has available seats
            if (trip.getAvailableSeats() <= 0) {
                request.setAttribute("error", "Sorry, this trip is fully booked");
                request.getRequestDispatcher("/trips/search").forward(request, response);
                return;
            }
            
            // Get user ID from session if user is logged in
            HttpSession session = request.getSession(false);
            Integer userId = null;
            FareRules.UserCategory userCategory = FareRules.UserCategory.REGULAR; // Default
            
            if (session != null && session.getAttribute("userId") != null) {
                userId = (Integer) session.getAttribute("userId");
                
                // Get user category from session if available
                if (session.getAttribute("userCategory") != null) {
                    String category = (String) session.getAttribute("userCategory");
                    try {
                        userCategory = FareRules.UserCategory.fromString(category);
                    } catch (IllegalArgumentException e) {
                        // Invalid category, use default
                    }
                }
            }
            
            // Convert trip travel type to fare rules travel type
            FareRules.TravelType fareRulesTravelType = convertTravelType(trip.getTravelType());
            
            // Calculate fare estimates for each ticket type
            Map<FareRules.TicketType, BigDecimal> fareEstimates = new HashMap<>();
            
            for (FareRules.TicketType type : FareRules.TicketType.values()) {
                // Get fare rule for this travel type, ticket type, and user category
                FareRules fareRule = TicketFactory.getFareRule(
                    fareRulesTravelType, type, userCategory);
                
                // Calculate fare (applying user category discounts)
                BigDecimal fare = fareRule.calculateUserDiscountedFare();
                fareEstimates.put(type, fare);
            }
            
            // Set fare estimates in request
            request.setAttribute("fareEstimates", fareEstimates);
            
            // Set trip details in request attribute
            request.setAttribute("trip", trip);
            
            // Set selected ticket type if provided
            if (ticketTypeStr != null && !ticketTypeStr.isEmpty()) {
                try {
                    FareRules.TicketType selectedType = FareRules.TicketType.fromString(ticketTypeStr);
                    request.setAttribute("selectedTicketType", selectedType);
                } catch (IllegalArgumentException e) {
                    // Invalid ticket type, ignore
                }
            }
            
            // Forward to trip details page
            request.getRequestDispatcher("/WEB-INF/views/tripDetails.jsp").forward(request, response);
            
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid Trip ID");
            request.getRequestDispatcher("/trips/search").forward(request, response);
        }
    }
    
    /**
     * Handles POST requests to process trip booking.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Get the trip ID from request parameter
        String tripIdStr = request.getParameter("tripId");
        String ticketTypeStr = request.getParameter("ticketType");
        
        // Check if user is logged in
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login?redirect=trips/details?tripId=" + tripIdStr);
            return;
        }
        
        // Validate parameters
        if (tripIdStr == null || tripIdStr.trim().isEmpty() || 
            ticketTypeStr == null || ticketTypeStr.trim().isEmpty()) {
            request.setAttribute("error", "Trip ID and Ticket Type are required");
            request.getRequestDispatcher("/trips/details?tripId=" + tripIdStr).forward(request, response);
            return;
        }
        
        try {
            int tripId = Integer.parseInt(tripIdStr);
            int userId = (Integer) session.getAttribute("userId");
            
            // Get the trip details
            Trip trip = tripDAO.getTripById(tripId);
            if (trip == null) {
                request.setAttribute("error", "Trip not found");
                request.getRequestDispatcher("/trips/search").forward(request, response);
                return;
            }
            
            // Get user category from session
            FareRules.UserCategory userCategory = FareRules.UserCategory.REGULAR; // Default
            if (session.getAttribute("userCategory") != null) {
                String category = (String) session.getAttribute("userCategory");
                try {
                    userCategory = FareRules.UserCategory.fromString(category);
                } catch (IllegalArgumentException e) {
                    // Invalid category, use default
                }
            }
            
            // Parse ticket type
            FareRules.TicketType ticketType;
            try {
                ticketType = FareRules.TicketType.fromString(ticketTypeStr);
            } catch (IllegalArgumentException e) {
                // Invalid ticket type
                request.setAttribute("error", "Invalid ticket type selected");
                request.getRequestDispatcher("/trips/details?tripId=" + tripIdStr).forward(request, response);
                return;
            }
            
            // Convert travel type
            FareRules.TravelType fareRuleTravelType = convertTravelType(trip.getTravelType());
            
            // Get fare rule
            FareRules fareRule = TicketFactory.getFareRule(
                fareRuleTravelType, ticketType, userCategory);
            
            // Create ticket using factory
            com.lyvo.factory.Ticket ticket = TicketFactory.createTicket(
                userId, tripId, fareRule, ticketType);
                
            // Reserve a seat on the trip
            boolean reserved = tripDAO.reserveSeat(tripId);
            
            if (!reserved) {
                request.setAttribute("error", "Failed to reserve seat. The trip might be fully booked.");
                request.getRequestDispatcher("/trips/details?tripId=" + tripIdStr).forward(request, response);
                return;
            }
            
            // Store booking information in session
            session.setAttribute("bookingTripId", tripId);
            session.setAttribute("bookingTicketType", ticketType.name());
            session.setAttribute("bookingTicketPrice", ticket.getPrice());
            session.setAttribute("bookingTicket", ticket);
            
            // Redirect to the payment page
            response.sendRedirect(request.getContextPath() + "/payment/checkout");
            
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid Trip ID");
            request.getRequestDispatcher("/trips/search").forward(request, response);
        }
    }
}
