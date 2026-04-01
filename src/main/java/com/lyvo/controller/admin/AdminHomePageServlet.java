package com.lyvo.controller.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;


/**
 * Servlet implementation for the Admin Home Page.
 * Handles requests to display the admin dashboard with statistics.
 */
@WebServlet("/admin/home")
public class AdminHomePageServlet extends HttpServlet {
    /**
     * Handles GET requests to display the admin home page.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Forward to the admin home page JSP
        request.getRequestDispatcher("/WEB-INF/views/admin/adminHomePage.jsp").forward(request, response);
    }
}
