package com.lyvo.controller;

import com.lyvo.dao.TicketDAO;
import com.lyvo.model.Ticket;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Servlet implementation class PaymentConfirmationServlet.
 * Handles displaying the ticket purchase confirmation.
 */
@WebServlet("/payment/confirmation")
public class PaymentConfirmationServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final TicketDAO ticketDAO = new TicketDAO();
    
    /**
     * Handles GET requests to display the confirmation page.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Check if user is logged in
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }
        
        // Get confirmed ticket ID from session
        Integer ticketId = (Integer) session.getAttribute("confirmedTicketId");
        
        if (ticketId == null) {
            response.sendRedirect(request.getContextPath() + "/trips/search");
            return;
        }
        
        // Get ticket details
        Ticket ticket = ticketDAO.getTicketById(ticketId);
        if (ticket == null) {
            request.setAttribute("error", "Ticket information not found");
            request.getRequestDispatcher("/trips/search").forward(request, response);
            return;
        }
        
        // Set attributes for the confirmation page
        request.setAttribute("ticket", ticket);
        
        // Remove confirmed ticket ID from session after retrieving it
        session.removeAttribute("confirmedTicketId");
        
        // Forward to the confirmation page
        request.getRequestDispatcher("/WEB-INF/views/confirmationTicket.jsp").forward(request, response);
    }
}
