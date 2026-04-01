package com.lyvo.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Servlet that handles user logout for the Lyvo Bus Ticketing System.
 * Maps to the /auth/logout URL pattern.
 */
@WebServlet("/auth/logout")
public class LogoutServlet extends HttpServlet {
    
    /**
     * Both GET and POST requests will log out the user
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        processLogout(request, response);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        processLogout(request, response);
    }
    
    /**
     * Helper method to handle the logout process
     */
    private void processLogout(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Get the current session
        HttpSession session = request.getSession(false);
        
        // If session exists, invalidate it
        if (session != null) {
            session.invalidate();
        }
        
        // Add a message to indicate successful logout
        request.getSession(true).setAttribute("message", "You have been successfully logged out.");
        
        // Redirect to login page
        response.sendRedirect(request.getContextPath() + "/login.jsp");
    }
}
