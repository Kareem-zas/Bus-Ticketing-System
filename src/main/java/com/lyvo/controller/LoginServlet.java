package com.lyvo.controller;

import com.lyvo.dao.UserDAO;
import com.lyvo.model.Users;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Servlet that handles user authentication for the Lyvo Bus Ticketing System.
 * Maps to the /auth/login URL pattern and the root URL pattern.
 */
@WebServlet(urlPatterns = {"/auth/login", ""})
public class LoginServlet extends HttpServlet {
    
    private UserDAO userDAO = new UserDAO();
    
    /**
     * GET method to display the login page
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Forward to login page
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }
    
    /**
     * POST method to process login form submission
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Get login form data
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        
        // Validate inputs (basic validation)
        if (username == null || username.trim().isEmpty() || 
            password == null || password.trim().isEmpty()) {
            request.setAttribute("error", "Username and password are required");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }
        
        // Authenticate user
        Users user = userDAO.authenticateUser(username, password);
        
        if (user != null) {
            // Create session and store user information
            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("userRole", user.getRole().getValue());
            
            // Forward to appropriate JSP based on user role
            if (user.getRole() == Users.Role.ADMIN) {
                request.getRequestDispatcher("/WEB-INF/views/admin/adminHomePage.jsp").forward(request, response);
            } else {
                request.getRequestDispatcher("/WEB-INF/views/homePage.jsp").forward(request, response);
            }
        } else {
            // Authentication failed
            request.setAttribute("error", "Invalid username or password");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }
    }
}
