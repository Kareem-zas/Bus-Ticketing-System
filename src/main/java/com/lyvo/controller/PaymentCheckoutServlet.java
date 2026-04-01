package com.lyvo.controller;

import com.lyvo.dao.TicketDAO;
import com.lyvo.dao.TicketPurchasesDAO;
import com.lyvo.dao.TripDAO;
import com.lyvo.dao.FactoryTicketDAO;
import com.lyvo.factory.TicketAdapter;
import com.lyvo.model.Ticket;
import com.lyvo.model.TicketPurchase;
import com.lyvo.model.Trip;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * Servlet implementation class PaymentCheckoutServlet.
 * Handles payment processing for ticket purchases.
 */
@WebServlet("/payment/checkout")
public class PaymentCheckoutServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final TicketDAO ticketDAO = new TicketDAO();
    private final TripDAO tripDAO = new TripDAO();
    private final FactoryTicketDAO factoryTicketDAO = new FactoryTicketDAO();
    private final TicketPurchasesDAO ticketPurchasesDAO = new TicketPurchasesDAO();
    
    /**
     * Handles GET requests to display the checkout form.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Check if user is logged in
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login?redirect=payment/checkout");
            return;
        }
        
        // Check if booking information exists in session
        Integer tripId = (Integer) session.getAttribute("bookingTripId");
        String ticketType = (String) session.getAttribute("bookingTicketType");
        BigDecimal ticketPrice = (BigDecimal) session.getAttribute("bookingTicketPrice");
        
        if (tripId == null || ticketType == null || ticketPrice == null) {
            response.sendRedirect(request.getContextPath() + "/trips/search");
            return;
        }
        
        // Get trip details
        Trip trip = tripDAO.getTripById(tripId);
        if (trip == null) {
            request.setAttribute("error", "Trip information not found");
            request.getRequestDispatcher("/trips/search").forward(request, response);
            return;
        }
        
        // Set attributes for the checkout page
        request.setAttribute("trip", trip);
        request.setAttribute("ticketType", ticketType);
        request.setAttribute("ticketPrice", ticketPrice);
        
        // Forward to the checkout page
        request.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(request, response);
    }
    
    /**
     * Handles POST requests to process the payment.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Check if user is logged in
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login?redirect=payment/checkout");
            return;
        }

        // Get user ID from session
        int userId = (Integer) session.getAttribute("userId");

        // Get booking information from session
        Integer tripId = (Integer) session.getAttribute("bookingTripId");
        String ticketType = (String) session.getAttribute("bookingTicketType");
        BigDecimal ticketPrice = (BigDecimal) session.getAttribute("bookingTicketPrice");

        // Validate booking information
        if (tripId == null || ticketType == null || ticketPrice == null) {
            response.sendRedirect(request.getContextPath() + "/trips/search");
            return;
        }

        // Get trip details
        Trip trip = tripDAO.getTripById(tripId);
        if (trip == null) {
            response.sendRedirect(request.getContextPath() + "/trips/search");
            return;
        }

        // Always proceed to ticket creation (no payment validation)
        com.lyvo.factory.Ticket factoryTicket = (com.lyvo.factory.Ticket) session.getAttribute("bookingTicket");
        int ticketId;
        if (factoryTicket != null) {
            ticketId = factoryTicketDAO.saveTicket(factoryTicket);
        } else {
            Ticket ticket = TicketAdapter.createModelTicket(
                userId,
                tripId,
                ticketType,
                trip.getTravelType().getValue(),
                ticketPrice,
                new java.util.Date()
            );
            ticketId = ticketDAO.saveTicket(ticket);
        }

        if (ticketId > 0) {
            tripDAO.confirmBooking(tripId);
            
            // Save to ticket_purchases table
            try {
                // Convert ticket type format from "One-Trip" to corresponding enum TicketPurchase.TicketType
                TicketPurchase.TicketType purchaseTicketType;
                switch (ticketType) {
                    case "One-Trip":
                        purchaseTicketType = TicketPurchase.TicketType.ONE_TRIP;
                        break;
                    case "Daily Pass":
                        purchaseTicketType = TicketPurchase.TicketType.DAILY_PASS;
                        break;
                    case "Weekly Pass":
                        purchaseTicketType = TicketPurchase.TicketType.WEEKLY_PASS;
                        break;
                    case "Monthly Pass":
                        purchaseTicketType = TicketPurchase.TicketType.MONTHLY_PASS;
                        break;
                    default:
                        throw new IllegalArgumentException("Unknown ticket type: " + ticketType);
                }
                
                TicketPurchase purchase = new TicketPurchase(
                    userId,
                    tripId,
                    purchaseTicketType,
                    ticketPrice, // Using ticket price as base fare
                    ticketPrice  // Using ticket price as total fare (no discounts applied)
                );
                int purchaseId = ticketPurchasesDAO.saveTicketPurchase(purchase);
                if (purchaseId <= 0) {
                    System.err.println("Failed to save ticket purchase record for ticket ID: " + ticketId);
                }
            } catch (IllegalArgumentException e) {
                System.err.println("Error saving ticket purchase: " + e.getMessage());
                e.printStackTrace();
            } catch (Exception e) {
                System.err.println("Unexpected error saving ticket purchase: " + e.getMessage());
                e.printStackTrace();
            }

            // Track recent tickets in session
            @SuppressWarnings("unchecked")
            java.util.LinkedList<Integer> recentTickets = (java.util.LinkedList<Integer>) session.getAttribute("recentTickets");
            if (recentTickets == null) {
                recentTickets = new java.util.LinkedList<>();
            }
            recentTickets.addFirst(ticketId);
            if (recentTickets.size() > 5) { // Keep only the 5 most recent
                recentTickets.removeLast();
            }
            session.setAttribute("recentTickets", recentTickets);

            session.removeAttribute("bookingTripId");
            session.removeAttribute("bookingTicketType");
            session.removeAttribute("bookingTicketPrice");
            session.removeAttribute("bookingTicket");
            session.setAttribute("confirmedTicketId", ticketId);
            response.sendRedirect(request.getContextPath() + "/payment/confirmation");
        } else {
            // If ticket creation fails, just redirect to search (no payment error)
            response.sendRedirect(request.getContextPath() + "/trips/search");
        }
    }
}
