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
import java.util.List;

/**
 * Servlet implementation class UserTicketsServlet.
 * Handles requests for viewing a user's ticket purchase history.
 */
@WebServlet("/user/tickets")
public class UserTicketsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final TicketDAO ticketDAO = new TicketDAO();
    
    /**
     * Handles GET requests to display the user's ticket history.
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
        
        // Get pagination parameters
        String pageStr = request.getParameter("page");
        int page = 1; // Default to first page
        int pageSize = 10; // Default page size
        
        if (pageStr != null && !pageStr.trim().isEmpty()) {
            try {
                page = Integer.parseInt(pageStr);
                if (page < 1) {
                    page = 1;
                }
            } catch (NumberFormatException e) {
                // Invalid page parameter, use default
            }
        }
        
        // Get tickets for this user
        List<Ticket> tickets = ticketDAO.getTicketsByUserId(userId);
        
        // Calculate pagination details
        int totalTickets = tickets.size();
        int totalPages = (int) Math.ceil((double) totalTickets / pageSize);
        
        // Adjust page number if it's beyond the total pages
        if (page > totalPages && totalPages > 0) {
            page = totalPages;
        }
        
        // Get the tickets for the current page
        int startIndex = (page - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalTickets);
        
        List<Ticket> pageTickets;
        if (startIndex < totalTickets) {
            pageTickets = tickets.subList(startIndex, endIndex);
        } else {
            pageTickets = List.of(); // Empty list for invalid page
        }
        
        // Set attributes for the JSP
        request.setAttribute("tickets", pageTickets);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalTickets", totalTickets);
        
        // Forward to the user tickets page
        request.getRequestDispatcher("/WEB-INF/views/userTickets.jsp").forward(request, response);
    }
}
