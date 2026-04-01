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
 * Servlet implementation class ViewTicketServlet.
 * Handles requests for viewing detailed information about a specific ticket.
 */
@WebServlet("/user/tickets/view")
public class ViewTicketServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final TicketDAO ticketDAO = new TicketDAO();
    
    /**
     * Handles GET requests to display details of a specific ticket.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Check if user is logged in
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login?redirect=user/tickets");
            return;
        }
        
        // Get user ID from session
        int userId = (Integer) session.getAttribute("userId");
        
        // Get ticket ID from request parameter
        String ticketIdStr = request.getParameter("id");
        if (ticketIdStr == null || ticketIdStr.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/user/tickets");
            return;
        }
        
        try {
            int ticketId = Integer.parseInt(ticketIdStr);
            
            // Get the ticket
            Ticket ticket = ticketDAO.getTicketById(ticketId);
            
            // Verify ticket exists and belongs to this user
            if (ticket == null || ticket.getUserId() != userId) {
                request.setAttribute("error", "Ticket not found or you don't have permission to view it");
                request.getRequestDispatcher("/WEB-INF/views/userTickets.jsp").forward(request, response);
                return;
            }
            
            // Set ticket in request
            request.setAttribute("ticket", ticket);
            
            // Forward to the view ticket page
            request.getRequestDispatcher("/WEB-INF/views/viewTicket.jsp").forward(request, response);
            
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/user/tickets");
        }
    }
}
