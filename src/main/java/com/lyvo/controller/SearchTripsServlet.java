package com.lyvo.controller;

import com.lyvo.dao.TripDAO;
import com.lyvo.model.Trip;
import com.lyvo.model.Trip.TravelType;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet implementation class SearchTripsServlet.
 * Handles requests for searching bus trips based on origin, destination, travel type, and date.
 */
@WebServlet("/trips/search")
public class SearchTripsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final TripDAO tripDAO = new TripDAO();
    
    /**
     * Handles GET requests to display the search form.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/searchTrips.jsp").forward(request, response);
    }
    
    /*
     * Handles POST requests to process the search form and display results.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Get form parameters
        String origin = request.getParameter("origin");
        String destination = request.getParameter("destination");
        String travelTypeStr = request.getParameter("travelType");
        String travelDateStr = request.getParameter("travelDate");
        
        // Validate required fields
        if (origin == null || origin.trim().isEmpty() ||
            destination == null || destination.trim().isEmpty() ||
            travelDateStr == null || travelDateStr.trim().isEmpty()) {
            
            request.setAttribute("error", "Please fill in all required fields");
            request.getRequestDispatcher("/WEB-INF/views/searchTrips.jsp").forward(request, response);
            return;
        }
        
        try {
            // Parse the travel date
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            Date travelDate = dateFormat.parse(travelDateStr);
            
            // Search for trips based on provided parameters
            List<Trip> trips;
            
            // If travel type is provided, use it in the search
            if (travelTypeStr != null && !travelTypeStr.trim().isEmpty()) {
                TravelType travelType = TravelType.fromString(travelTypeStr);
                trips = tripDAO.searchAvailableTrips(origin, destination, travelType, travelDate);
            } else {
                // Otherwise search without travel type constraint
                trips = tripDAO.searchAvailableTrips(origin, destination, travelDate);
            }
            
            // Set search results in request attribute
            request.setAttribute("trips", trips);
            request.setAttribute("searched", true);
            
            // Log search results for debugging
            System.out.println("Search Results - Origin: " + origin + ", Destination: " + destination +
                              ", Travel Type: " + travelTypeStr + ", Date: " + travelDateStr);
            System.out.println("Found " + trips.size() + " trips");
            
            // Forward to results page
            request.getRequestDispatcher("/WEB-INF/views/tripResults.jsp").forward(request, response);
            
        } catch (ParseException e) {
            // Handle date parsing error
            request.setAttribute("error", "Invalid date format. Please use YYYY-MM-DD format.");
            request.getRequestDispatcher("/WEB-INF/views/searchTrips.jsp").forward(request, response);
        } catch (IllegalArgumentException e) {
            // Handle invalid travel type
            request.setAttribute("error", "Invalid travel type: " + travelTypeStr);
            request.getRequestDispatcher("/WEB-INF/views/searchTrips.jsp").forward(request, response);
        }
    }
}