package com.lyvo.dao;

import com.lyvo.jdbc.DBConnection;
import com.lyvo.model.Trip;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Data Access Object for Trip entities.
 * Handles database operations for trips.
 */
public class TripDAO {
    
    /**
     * Get a trip by its ID
     * 
     * @param tripId the ID of the trip to retrieve
     * @return the Trip object or null if not found
     */
    public Trip getTripById(int tripId) {
        String sql = "SELECT * FROM trips WHERE trip_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, tripId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTrip(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Search for trips based on various criteria
     * 
     * @param origin the origin location
     * @param destination the destination location
     * @param travelType the type of travel (CITY or INTER_CITY)
     * @param travelDate the date of travel
     * @return List of trips matching the criteria
     */
    public List<Trip> searchTrips(String origin, String destination, Trip.TravelType travelType, Date travelDate) {
        List<Trip> trips = new ArrayList<>();
        StringBuilder queryBuilder = new StringBuilder("SELECT * FROM trips WHERE 1=1");
        List<Object> parameters = new ArrayList<>();
        
        if (origin != null && !origin.isEmpty()) {
            queryBuilder.append(" AND origin LIKE ?");
            parameters.add("%" + origin + "%");
        }
        
        if (destination != null && !destination.isEmpty()) {
            queryBuilder.append(" AND destination LIKE ?");
            parameters.add("%" + destination + "%");
        }
        
        if (travelType != null) {
            queryBuilder.append(" AND travel_type = ?");
            parameters.add(travelType.getValue()); // Use getValue() instead of name()
        }
        
        if (travelDate != null) {
            queryBuilder.append(" AND DATE(departure_time) = ?");
            parameters.add(new java.sql.Date(travelDate.getTime()));
        }
        
        // Only show trips with available seats
        queryBuilder.append(" AND (total_seats - booked_seats - reserved_seats) > 0");
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(queryBuilder.toString())) {
            
            for (int i = 0; i < parameters.size(); i++) {
                stmt.setObject(i + 1, parameters.get(i));
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Trip trip = mapResultSetToTrip(rs);
                    trips.add(trip);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        System.out.println("Query: " + queryBuilder.toString());
        System.out.println("Parameters: " + parameters);
        System.out.println("Found " + trips.size() + " trips");
        
        return trips;
    }
    
    /**
     * Search for available trips with specific travel type
     * 
     * @param origin the origin location
     * @param destination the destination location
     * @param travelType the type of travel (CITY or INTER_CITY)
     * @param travelDate the date of travel
     * @return List of available trips matching the criteria
     */
    public List<Trip> searchAvailableTrips(String origin, String destination, Trip.TravelType travelType, Date travelDate) {
        // We can reuse the searchTrips method since it already filters for available seats
        return searchTrips(origin, destination, travelType, travelDate);
    }
    
    /**
     * Search for available trips without specifying travel type
     * 
     * @param origin the origin location
     * @param destination the destination location
     * @param travelDate the date of travel
     * @return List of available trips matching the criteria
     */
    public List<Trip> searchAvailableTrips(String origin, String destination, Date travelDate) {
        // Call searchTrips with null travelType to search for all types
        return searchTrips(origin, destination, null, travelDate);
    }
    
    /**
     * Reserve a seat on a trip (atomically)
     * 
     * @param tripId the ID of the trip
     * @return true if successful, false otherwise
     */
    public synchronized boolean reserveSeat(int tripId) {
        String sql = "UPDATE trips SET reserved_seats = reserved_seats + 1 WHERE trip_id = ? AND (reserved_seats + booked_seats) < total_seats";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, tripId);
            int rowsAffected = stmt.executeUpdate();
            
            return rowsAffected == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Cancel a reservation for a seat (atomically)
     * 
     * @param tripId the ID of the trip
     * @return true if successful, false otherwise
     */
    public synchronized boolean cancelReservation(int tripId) {
        String sql = "UPDATE trips SET reserved_seats = reserved_seats - 1 WHERE trip_id = ? AND reserved_seats > 0";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, tripId);
            int rowsAffected = stmt.executeUpdate();
            
            return rowsAffected == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Confirm booking of a seat (atomically)
     * This decreases the reserved_seats count and increases booked_seats count
     * 
     * @param tripId the ID of the trip
     * @return true if successful, false otherwise
     */
    public synchronized boolean confirmBooking(int tripId) {
        String sql = "UPDATE trips SET booked_seats = booked_seats + 1, reserved_seats = reserved_seats - 1 WHERE trip_id = ? AND reserved_seats > 0";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, tripId);
            int rowsAffected = stmt.executeUpdate();
            
            return rowsAffected == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Book a seat directly without prior reservation (atomically)
     * 
     * @param tripId the ID of the trip
     * @return true if successful, false otherwise
     */
    public synchronized boolean bookSeat(int tripId) {
        String sql = "UPDATE trips SET booked_seats = booked_seats + 1 WHERE trip_id = ? AND (reserved_seats + booked_seats) < total_seats";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, tripId);
            int rowsAffected = stmt.executeUpdate();
            
            return rowsAffected == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Count the number of active trips (trips that have not departed yet)
     * 
     * @return the count of active trips
     */
    public int countActiveTrips() {
        String sql = "SELECT COUNT(*) FROM trips WHERE departure_time > NOW()";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return 0;
    }
    
    /**
     * Count the number of bookings made today
     * 
     * @return the count of today's bookings
     */
    public int countTodayBookings() {
        String sql = "SELECT SUM(booked_seats) FROM trips WHERE DATE(departure_time) = CURDATE()";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return 0;
    }
    
    /**
     * Calculate the total revenue for the current month
     * 
     * @return the total revenue for the month
     */
    public double calculateMonthlyRevenue() {
        String sql = "SELECT SUM(total_fare) FROM ticket_purchases WHERE MONTH(purchase_date) = MONTH(CURRENT_DATE()) AND YEAR(purchase_date) = YEAR(CURRENT_DATE())";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return 0.0;
    }
    
    /**
     * Get all trips from the database
     * 
     * @return List of all trips
     */
    public List<Trip> getAllTrips() {
        List<Trip> trips = new ArrayList<>();
        String sql = "SELECT * FROM trips ORDER BY departure_time";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Trip trip = mapResultSetToTrip(rs);
                trips.add(trip);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return trips;
    }

    /**
     * Add a new trip to the database
     * 
     * @param trip the Trip object to add
     * @return true if successful, false otherwise
     */
    public boolean addTrip(Trip trip) {
        String sql = "INSERT INTO trips (origin, destination, travel_type, departure_time, arrival_time, total_seats) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, trip.getOrigin());
            stmt.setString(2, trip.getDestination());
            stmt.setString(3, trip.getTravelType().getValue());
            stmt.setTimestamp(4, new java.sql.Timestamp(trip.getDepartureTime().getTime()));
            stmt.setTimestamp(5, new java.sql.Timestamp(trip.getArrivalTime().getTime()));
            stmt.setInt(6, trip.getTotalSeats());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Update an existing trip in the database
     * 
     * @param trip the Trip object with updated details
     * @return true if successful, false otherwise
     */
    public boolean updateTrip(Trip trip) {
        String sql = "UPDATE trips SET origin = ?, destination = ?, travel_type = ?, "
                   + "departure_time = ?, arrival_time = ?, total_seats = ? "
                   + "WHERE trip_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, trip.getOrigin());
            stmt.setString(2, trip.getDestination());
            stmt.setString(3, trip.getTravelType().getValue());
            stmt.setTimestamp(4, new java.sql.Timestamp(trip.getDepartureTime().getTime()));
            stmt.setTimestamp(5, new java.sql.Timestamp(trip.getArrivalTime().getTime()));
            stmt.setInt(6, trip.getTotalSeats());
            stmt.setInt(7, trip.getTripId());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Delete a trip from the database
     * 
     * @param tripId the ID of the trip to delete
     * @return true if successful, false otherwise
     */
    public boolean deleteTrip(int tripId) {
        String sql = "DELETE FROM trips WHERE trip_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, tripId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            // This may fail if there are foreign key constraints
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Maps a ResultSet row to a Trip object
     * 
     * @param rs the ResultSet containing trip data
     * @return a Trip object
     * @throws SQLException if a database error occurs
     */
    private Trip mapResultSetToTrip(ResultSet rs) throws SQLException {
        int tripId = rs.getInt("trip_id");
        String origin = rs.getString("origin");
        String destination = rs.getString("destination");
        Trip.TravelType travelType = Trip.TravelType.fromString(rs.getString("travel_type"));
        Date departureTime = rs.getTimestamp("departure_time");
        Date arrivalTime = rs.getTimestamp("arrival_time");
        int totalSeats = rs.getInt("total_seats");
        int bookedSeats = rs.getInt("booked_seats");
        int reservedSeats = rs.getInt("reserved_seats");
        
        return new Trip(tripId, origin, destination, travelType,
                      departureTime, arrivalTime, totalSeats,
                      bookedSeats, reservedSeats);
    }
}