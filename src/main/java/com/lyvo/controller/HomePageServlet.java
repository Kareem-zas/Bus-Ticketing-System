package com.lyvo.controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet for handling requests to the home page.
 * Maps to "/home" URL pattern which is used in the navigation bar links.
 */
@WebServlet("/home")
public class HomePageServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Handles GET requests by forwarding to the home page JSP.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Forward to the home page view
        request.getRequestDispatcher("/WEB-INF/views/homePage.jsp").forward(request, response);
    }
}
