package com.lyvo.controller.admin;

import com.lyvo.dao.TripDAO;
import com.lyvo.model.Trip;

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
import jakarta.servlet.http.HttpSession;

/**
 * Servlet for handling admin trip management operations
 * Supports: view trips, add, edit, and delete trips
 */
@WebServlet("/admin/trips")
public class ManageTripsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private TripDAO tripDAO;
    
    @Override
    public void init() {
        tripDAO = new TripDAO();
    }
    
    /**
     * GET request handler for displaying trip management page
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        
        if (action != null) {
            switch (action) {
                case "showAddForm":
                    // Show add trip form
                    request.setAttribute("showAddForm", true);
                    break;
                    
                case "showEditForm":
                    // Get trip ID to edit
                    try {
                        int tripId = Integer.parseInt(request.getParameter("tripId"));
                        Trip trip = tripDAO.getTripById(tripId);
                        if (trip != null) {
                            request.setAttribute("tripToEdit", trip);
                            request.setAttribute("showEditForm", true);
                        } else {
                            request.getSession().setAttribute("error", "Trip not found");
                        }
                    } catch (NumberFormatException e) {
                        request.getSession().setAttribute("error", "Invalid trip ID");
                    }
                    break;
                    
                case "showDeleteConfirm":
                    // Show delete confirmation
                    try {
                        int tripId = Integer.parseInt(request.getParameter("tripId"));
                        Trip trip = tripDAO.getTripById(tripId);
                        if (trip != null) {
                            request.setAttribute("tripToDelete", trip);
                            request.setAttribute("showDeleteConfirm", true);
                        } else {
                            request.getSession().setAttribute("error", "Trip not found");
                        }
                    } catch (NumberFormatException e) {
                        request.getSession().setAttribute("error", "Invalid trip ID");
                    }
                    break;
            }
        }
        
        // Fetch all trips from the database
        List<Trip> trips = tripDAO.getAllTrips();
        request.setAttribute("trips", trips);
        
        // Forward to the trips management JSP page
        request.getRequestDispatcher("/WEB-INF/views/admin/manageTrips.jsp").forward(request, response);
    }
    
    /**
     * POST request handler for processing trip operations (add, edit, delete)
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        HttpSession session = request.getSession();
        boolean success = false;
        String message = "";
        
        if (action == null) {
            session.setAttribute("error", "Invalid action specified");
            response.sendRedirect(request.getContextPath() + "/admin/trips");
            return;
        }
        
        switch (action) {
            case "add":
                success = handleAddTrip(request);
                message = success ? "Trip added successfully." : "Failed to add trip.";
                break;
                
            case "edit":
                success = handleEditTrip(request);
                message = success ? "Trip updated successfully." : "Failed to update trip.";
                break;
                
            case "delete":
                success = handleDeleteTrip(request);
                message = success ? "Trip deleted successfully." : "Failed to delete trip. It may have associated bookings.";
                break;
                
            default:
                session.setAttribute("error", "Unknown action: " + action);
                response.sendRedirect(request.getContextPath() + "/admin/trips");
                return;
        }
        
        // Set appropriate message in session
        if (success) {
            session.setAttribute("message", message);
        } else {
            session.setAttribute("error", message);
        }
        
        // Redirect back to the trips management page
        response.sendRedirect(request.getContextPath() + "/admin/trips");
    }
    
    /**
     * Handle adding a new trip
     * 
     * @param request the HTTP request containing trip data
     * @return true if successful, false otherwise
     */
    private boolean handleAddTrip(HttpServletRequest request) {
        try {
            // Extract trip data from request
            String origin = request.getParameter("origin");
            String destination = request.getParameter("destination");
            String travelTypeStr = request.getParameter("travelType");
            String departureTimeStr = request.getParameter("departureTime");
            String arrivalTimeStr = request.getParameter("arrivalTime");
            int totalSeats = Integer.parseInt(request.getParameter("totalSeats"));
            
            // Parse date strings to Date objects
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
            Date departureTime = dateFormat.parse(departureTimeStr);
            Date arrivalTime = dateFormat.parse(arrivalTimeStr);
            
            // Convert travel type string to enum
            Trip.TravelType travelType = Trip.TravelType.fromString(travelTypeStr);
            
            // Create new trip object
            Trip trip = new Trip(origin, destination, travelType, departureTime, arrivalTime, totalSeats);
            
            // Add trip to database
            return tripDAO.addTrip(trip);
            
        } catch (ParseException | IllegalArgumentException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Handle editing an existing trip
     * 
     * @param request the HTTP request containing updated trip data
     * @return true if successful, false otherwise
     */
    private boolean handleEditTrip(HttpServletRequest request) {
        try {
            // Extract trip data from request
            int tripId = Integer.parseInt(request.getParameter("tripId"));
            String origin = request.getParameter("origin");
            String destination = request.getParameter("destination");
            String travelTypeStr = request.getParameter("travelType");
            String departureTimeStr = request.getParameter("departureTime");
            String arrivalTimeStr = request.getParameter("arrivalTime");
            int totalSeats = Integer.parseInt(request.getParameter("totalSeats"));
            
            // Get existing trip to preserve booked and reserved seats
            Trip existingTrip = tripDAO.getTripById(tripId);
            if (existingTrip == null) {
                return false;
            }
            
            // Parse date strings to Date objects
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
            Date departureTime = dateFormat.parse(departureTimeStr);
            Date arrivalTime = dateFormat.parse(arrivalTimeStr);
            
            // Convert travel type string to enum
            Trip.TravelType travelType = Trip.TravelType.fromString(travelTypeStr);
            
            // Create updated trip object
            Trip updatedTrip = new Trip(tripId, origin, destination, travelType, 
                                      departureTime, arrivalTime, totalSeats,
                                      existingTrip.getBookedSeats(), existingTrip.getReservedSeats());
            
            // Update trip in database
            return tripDAO.updateTrip(updatedTrip);
            
        } catch (ParseException | IllegalArgumentException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Handle deleting a trip
     * 
     * @param request the HTTP request containing trip ID to delete
     * @return true if successful, false otherwise
     */
    private boolean handleDeleteTrip(HttpServletRequest request) {
        try {
            // Extract trip ID from request
            int tripId = Integer.parseInt(request.getParameter("tripId"));
            
            // Delete trip from database
            return tripDAO.deleteTrip(tripId);
            
        } catch (NumberFormatException e) {
            e.printStackTrace();
            return false;
        }
    }
}