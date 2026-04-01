package com.lyvo.controller;

import com.lyvo.dao.UserDAO;
import com.lyvo.model.Users;
import com.lyvo.model.Users.Role;
import com.lyvo.model.Users.UserCategory;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Servlet that handles user registration for the Lyvo Bus Ticketing System.
 * Maps to the /auth/signup URL pattern.
 */
@WebServlet("/auth/signup")
public class SignupServlet extends HttpServlet {
    
    private UserDAO userDAO = new UserDAO();
    
    /**
     * GET method to display the signup page
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Forward to signup page
        request.getRequestDispatcher("/WEB-INF/views/signup.jsp").forward(request, response);
    }
    
    /**
     * POST method to process signup form submission
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Get signup form data
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String userCategoryValue = request.getParameter("userCategory");
        
        // Basic validation
        if (username == null || username.trim().isEmpty() ||
            password == null || password.trim().isEmpty() ||
            confirmPassword == null || confirmPassword.trim().isEmpty() ||
            fullName == null || fullName.trim().isEmpty() ||
            email == null || email.trim().isEmpty()) {
            
            request.setAttribute("error", "All fields are required");
            request.getRequestDispatcher("/WEB-INF/views/signup.jsp").forward(request, response);
            return;
        }
        
        // Password confirmation check
        if (!password.equals(confirmPassword)) {
            request.setAttribute("error", "Passwords do not match");
            request.getRequestDispatcher("/WEB-INF/views/signup.jsp").forward(request, response);
            return;
        }
        
        // Check if username already exists
        if (userDAO.getUserByUsername(username) != null) {
            request.setAttribute("error", "Username already exists");
            request.getRequestDispatcher("/WEB-INF/views/signup.jsp").forward(request, response);
            return;
        }
        
        // Create new user object
        Users newUser = new Users();
        newUser.setUsername(username);
        newUser.setPassword(password);  // In a real app, should hash the password
        newUser.setFullName(fullName);
        newUser.setEmail(email);
        newUser.setRole(Role.PASSENGER);  // Default role for signup is PASSENGER
        
        // Set user category
        UserCategory userCategory = UserCategory.REGULAR;
        if (userCategoryValue != null) {
            userCategory = UserCategory.fromString(userCategoryValue);
        }
        newUser.setUserCategory(userCategory);
        
        // Add user to database
        boolean success = userDAO.addUser(newUser);
        
        if (success) {
            // Auto-login after successful registration
            Users authenticatedUser = userDAO.authenticateUser(username, password);
            
            if (authenticatedUser != null) {
                // Create session and store user information
                HttpSession session = request.getSession();
                session.setAttribute("user", authenticatedUser);
                session.setAttribute("userId", authenticatedUser.getId());
                session.setAttribute("username", authenticatedUser.getUsername());
                session.setAttribute("userRole", authenticatedUser.getRole().getValue());
                
                // Forward to passenger home page
                request.getRequestDispatcher("/WEB-INF/views/homePage.jsp").forward(request, response);
            } else {
                // Redirect to login page with success message
                request.getSession().setAttribute("message", "Registration successful! Please log in.");
                response.sendRedirect(request.getContextPath() + "/login.jsp");
            }
        } else {
            // Registration failed
            request.setAttribute("error", "Registration failed. Please try again.");
            request.getRequestDispatcher("/WEB-INF/views/signup.jsp").forward(request, response);
        }
    }
}
