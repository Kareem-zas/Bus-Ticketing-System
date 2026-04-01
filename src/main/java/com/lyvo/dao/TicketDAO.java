package com.lyvo.dao;

import com.lyvo.jdbc.DBConnection;
import com.lyvo.model.Ticket;
import com.lyvo.model.Trip;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Ticket entities.
 * Handles database operations for tickets.
 */
public class TicketDAO {
    
    private final TripDAO tripDAO = new TripDAO();
    
    /**
     * Save a new ticket to the database
     * 
     * @param ticket the ticket to save
     * @return the generated ticket ID or -1 if unsuccessful
     */
    public int saveTicket(Ticket ticket) {
        String sql = "INSERT INTO tickets (user_id, trip_id, ticket_type, travel_type, price) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, ticket.getUserId());
            stmt.setInt(2, ticket.getTripId());
            stmt.setString(3, ticket.getTicketType());
            stmt.setString(4, ticket.getTravelType());
            stmt.setBigDecimal(5, ticket.getPrice());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 1) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return -1;
    }
    
    /**
     * Get a ticket by its ID
     * 
     * @param ticketId the ID of the ticket to retrieve
     * @return the Ticket object or null if not found
     */
    public Ticket getTicketById(int ticketId) {
        String sql = "SELECT * FROM tickets WHERE ticket_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, ticketId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Ticket ticket = mapResultSetToTicket(rs);
                    
                    // Load associated trip
                    Trip trip = tripDAO.getTripById(ticket.getTripId());
                    ticket.setTrip(trip);
                    
                    return ticket;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Get all tickets purchased by a specific user
     * 
     * @param userId the ID of the user
     * @return List of tickets purchased by the user
     */
    public List<Ticket> getTicketsByUserId(int userId) {
        List<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets WHERE user_id = ? ORDER BY purchase_time DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Ticket ticket = mapResultSetToTicket(rs);
                    
                    // Load associated trip
                    Trip trip = tripDAO.getTripById(ticket.getTripId());
                    ticket.setTrip(trip);
                    
                    tickets.add(ticket);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return tickets;
    }
    
    /**
     * Get all tickets for a specific trip
     * 
     * @param tripId the ID of the trip
     * @return List of tickets for the trip
     */
    public List<Ticket> getTicketsByTripId(int tripId) {
        List<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets WHERE trip_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, tripId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tickets.add(mapResultSetToTicket(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return tickets;
    }
    
    /**
     * Count the number of tickets sold for a specific trip
     * 
     * @param tripId the ID of the trip
     * @return the count of tickets sold
     */
    public int countTicketsByTripId(int tripId) {
        String sql = "SELECT COUNT(*) FROM tickets WHERE trip_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, tripId);
            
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
     * Calculate the total revenue from ticket sales
     * 
     * @return the total revenue
     */
    public BigDecimal calculateTotalRevenue() {
        String sql = "SELECT SUM(price) FROM tickets";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal(1) != null ? rs.getBigDecimal(1) : BigDecimal.ZERO;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return BigDecimal.ZERO;
    }
    
    /**
     * Calculate the revenue from ticket sales for a specific day
     * 
     * @param date the date to calculate revenue for
     * @return the daily revenue
     */
    public BigDecimal calculateDailyRevenue(java.util.Date date) {
        String sql = "SELECT SUM(price) FROM tickets WHERE DATE(purchase_time) = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, new java.sql.Date(date.getTime()));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal(1) != null ? rs.getBigDecimal(1) : BigDecimal.ZERO;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return BigDecimal.ZERO;
    }
    
    /**
     * Delete a ticket by its ID
     * 
     * @param ticketId the ID of the ticket to delete
     * @return true if successful, false otherwise
     */
    public boolean deleteTicket(int ticketId) {
        String sql = "DELETE FROM tickets WHERE ticket_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, ticketId);
            int rowsAffected = stmt.executeUpdate();
            
            return rowsAffected == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Maps a ResultSet row to a Ticket object
     * 
     * @param rs the ResultSet containing ticket data
     * @return a Ticket object
     * @throws SQLException if a database error occurs
     */
    private Ticket mapResultSetToTicket(ResultSet rs) throws SQLException {
        int ticketId = rs.getInt("ticket_id");
        int userId = rs.getInt("user_id");
        int tripId = rs.getInt("trip_id");
        String ticketType = rs.getString("ticket_type");
        String travelType = rs.getString("travel_type");
        BigDecimal price = rs.getBigDecimal("price");
        Timestamp purchaseTime = rs.getTimestamp("purchase_time");
        
        return new Ticket(ticketId, userId, tripId, ticketType, travelType, price, purchaseTime);
    }
}
