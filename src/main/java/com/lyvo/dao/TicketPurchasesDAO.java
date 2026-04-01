package com.lyvo.dao;

import com.lyvo.jdbc.DBConnection;
import com.lyvo.model.TicketPurchase;
import com.lyvo.model.TicketPurchase.TicketType;
import com.lyvo.model.Trip;
import com.lyvo.model.Users;
import com.lyvo.model.Users.UserCategory;

import java.math.BigDecimal;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Date;

/**
 * Data Access Object for TicketPurchase entities.
 * Handles database operations for ticket purchases.
 */
public class TicketPurchasesDAO {
    
    private final TripDAO tripDAO = new TripDAO();
    private final UserDAO userDAO = new UserDAO();
    
    // SQL query constants for reports
    private static final String SELECT_PURCHASES_BY_TICKET_TYPE = 
            "SELECT * FROM ticket_purchases WHERE ticket_type = ? ORDER BY purchase_date DESC";
    private static final String SELECT_PURCHASES_BY_USER_CATEGORY = 
            "SELECT tp.* FROM ticket_purchases tp " +
            "JOIN users u ON tp.user_id = u.id " +
            "WHERE u.user_category = ? ORDER BY tp.purchase_date DESC";
    private static final String COUNT_PURCHASES_BY_TICKET_TYPE = 
            "SELECT ticket_type, COUNT(*) as count FROM ticket_purchases GROUP BY ticket_type";
    private static final String COUNT_PURCHASES_BY_USER_CATEGORY = 
            "SELECT u.user_category, COUNT(*) as count " +
            "FROM ticket_purchases tp " +
            "JOIN users u ON tp.user_id = u.id " +
            "GROUP BY u.user_category";
    
    /**
     * Save a new ticket purchase to the database
     * 
     * @param purchase the ticket purchase to save
     * @return the generated purchase ID or -1 if unsuccessful
     */
    public int saveTicketPurchase(TicketPurchase purchase) {
        String sql = "INSERT INTO ticket_purchases (user_id, trip_id, ticket_type, base_fare, total_fare) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, purchase.getUserId());
            stmt.setInt(2, purchase.getTripId());
            stmt.setString(3, purchase.getTicketType().name());
            stmt.setBigDecimal(4, purchase.getBaseFare());
            stmt.setBigDecimal(5, purchase.getTotalFare());
            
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
     * Get a ticket purchase by its ID
     * 
     * @param purchaseId the ID of the purchase to retrieve
     * @return the TicketPurchase object or null if not found
     */
    public TicketPurchase getTicketPurchaseById(int purchaseId) {
        String sql = "SELECT * FROM ticket_purchases WHERE purchase_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, purchaseId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    TicketPurchase purchase = mapResultSetToTicketPurchase(rs);
                    
                    // Load associated trip
                    Trip trip = tripDAO.getTripById(purchase.getTripId());
                    purchase.setTrip(trip);
                    
                    return purchase;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Get all ticket purchases for a specific user
     * 
     * @param userId the ID of the user
     * @return List of ticket purchases made by the user
     */
    public List<TicketPurchase> getTicketPurchasesByUserId(int userId) {
        List<TicketPurchase> purchases = new ArrayList<>();
        String sql = "SELECT * FROM ticket_purchases WHERE user_id = ? ORDER BY purchase_date DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    TicketPurchase purchase = mapResultSetToTicketPurchase(rs);
                    
                    // Load associated trip
                    Trip trip = tripDAO.getTripById(purchase.getTripId());
                    purchase.setTrip(trip);
                    
                    purchases.add(purchase);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return purchases;
    }
    
    /**
     * Get all ticket purchases for a specific trip
     * 
     * @param tripId the ID of the trip
     * @return List of ticket purchases for the trip
     */
    public List<TicketPurchase> getTicketPurchasesByTripId(int tripId) {
        List<TicketPurchase> purchases = new ArrayList<>();
        String sql = "SELECT * FROM ticket_purchases WHERE trip_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, tripId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    purchases.add(mapResultSetToTicketPurchase(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return purchases;
    }
    
    /**
     * Get ticket purchases within a date range
     * 
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return List of ticket purchases within the date range
     */
    public List<TicketPurchase> getTicketPurchasesByDateRange(Date startDate, Date endDate) {
        List<TicketPurchase> purchases = new ArrayList<>();
        String sql = "SELECT * FROM ticket_purchases WHERE purchase_date BETWEEN ? AND ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, new Timestamp(startDate.getTime()));
            stmt.setTimestamp(2, new Timestamp(endDate.getTime()));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    purchases.add(mapResultSetToTicketPurchase(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return purchases;
    }
    
    /**
     * Calculate total revenue from all ticket purchases
     * 
     * @return the total revenue
     */
    public BigDecimal calculateTotalRevenue() {
        String sql = "SELECT SUM(total_fare) FROM ticket_purchases";
        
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
     * Calculate revenue within a specific date range
     * 
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return the revenue within the date range
     */
    public BigDecimal calculateRevenueByDateRange(Date startDate, Date endDate) {
        String sql = "SELECT SUM(total_fare) FROM ticket_purchases WHERE purchase_date BETWEEN ? AND ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, new Timestamp(startDate.getTime()));
            stmt.setTimestamp(2, new Timestamp(endDate.getTime()));
            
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
     * Count the number of purchases for a specific trip
     * 
     * @param tripId the ID of the trip
     * @return the count of purchases
     */
    public int countPurchasesByTripId(int tripId) {
        String sql = "SELECT COUNT(*) FROM ticket_purchases WHERE trip_id = ?";
        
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
     * Delete a ticket purchase
     * 
     * @param purchaseId the ID of the purchase to delete
     * @return true if successful, false otherwise
     */
    public boolean deleteTicketPurchase(int purchaseId) {
        String sql = "DELETE FROM ticket_purchases WHERE purchase_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, purchaseId);
            int rowsAffected = stmt.executeUpdate();
            
            return rowsAffected == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Maps a ResultSet row to a TicketPurchase object
     * 
     * @param rs the ResultSet containing purchase data
     * @return a TicketPurchase object
     * @throws SQLException if a database error occurs
     */
    private TicketPurchase mapResultSetToTicketPurchase(ResultSet rs) throws SQLException {
        int purchaseId = rs.getInt("purchase_id");
        int userId = rs.getInt("user_id");
        int tripId = rs.getInt("trip_id");
        String ticketTypeStr = rs.getString("ticket_type");
        BigDecimal baseFare = rs.getBigDecimal("base_fare");
        BigDecimal totalFare = rs.getBigDecimal("total_fare");
        Timestamp purchaseDate = rs.getTimestamp("purchase_date");
        
        TicketPurchase.TicketType ticketType = TicketPurchase.TicketType.valueOf(ticketTypeStr);
        
        return new TicketPurchase(purchaseId, userId, tripId, ticketType, baseFare, totalFare, purchaseDate);
    }
    
    /**
     * Get ticket purchases by ticket type
     * 
     * @param ticketType Type of ticket
     * @return List of ticket purchases of the specified ticket type
     */
    public List<TicketPurchase> getTicketPurchasesByTicketType(TicketType ticketType) {
        List<TicketPurchase> purchases = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_PURCHASES_BY_TICKET_TYPE)) {
            
            stmt.setString(1, ticketType.name());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    purchases.add(mapResultSetToTicketPurchase(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching ticket purchases by ticket type: " + e.getMessage());
        }
        
        return purchases;
    }
    
    /**
     * Get ticket purchases by user category
     * 
     * @param userCategory Category of users
     * @return List of ticket purchases made by users of the specified category
     */
    public List<TicketPurchase> getTicketPurchasesByUserCategory(String userCategory) {
        List<TicketPurchase> purchases = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_PURCHASES_BY_USER_CATEGORY)) {
            
            stmt.setString(1, userCategory);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    purchases.add(mapResultSetToTicketPurchase(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching ticket purchases by user category: " + e.getMessage());
        }
        
        return purchases;
    }
    
    /**
     * Count ticket purchases by date
     * 
     * @return Map with dates as keys and counts as values
     */
    public Map<String, Integer> countPurchasesByDate() {
        Map<String, Integer> countByDate = new HashMap<>();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        
        List<TicketPurchase> allPurchases = getTicketPurchasesByDateRange(new Date(0), new Date()); // All-time range
        for (TicketPurchase purchase : allPurchases) {
            String dateStr = dateFormat.format(purchase.getPurchaseDate());
            countByDate.put(dateStr, countByDate.getOrDefault(dateStr, 0) + 1);
        }
        
        return countByDate;
    }
    
    /**
     * Count ticket purchases by ticket type
     * 
     * @return Map with ticket types as keys and counts as values
     */
    public Map<String, Integer> countPurchasesByTicketType() {
        Map<String, Integer> countByTicketType = new HashMap<>();
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(COUNT_PURCHASES_BY_TICKET_TYPE)) {
            
            while (rs.next()) {
                String ticketType = rs.getString("ticket_type");
                int count = rs.getInt("count");
                
                // Convert from DB representation to display value
                String displayValue;
                try {
                    displayValue = TicketType.valueOf(ticketType).getDisplayValue();
                } catch (IllegalArgumentException e) {
                    displayValue = ticketType; // Fallback to raw value
                }
                
                countByTicketType.put(displayValue, count);
            }
            
        } catch (SQLException e) {
            System.err.println("Error counting ticket purchases by ticket type: " + e.getMessage());
        }
        
        return countByTicketType;
    }
    
    /**
     * Count ticket purchases by user category
     * 
     * @return Map with user categories as keys and counts as values
     */
    public Map<String, Integer> countPurchasesByUserCategory() {
        Map<String, Integer> countByUserCategory = new HashMap<>();
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(COUNT_PURCHASES_BY_USER_CATEGORY)) {
            
            while (rs.next()) {
                String userCategory = rs.getString("user_category");
                int count = rs.getInt("count");
                
                // Convert to capitalized format for display
                String displayValue = userCategory.substring(0, 1).toUpperCase() + userCategory.substring(1).toLowerCase();
                
                countByUserCategory.put(displayValue, count);
            }
            
        } catch (SQLException e) {
            System.err.println("Error counting ticket purchases by user category: " + e.getMessage());
        }
        
        // If no data is found, add placeholder default categories
        if (countByUserCategory.isEmpty()) {
            countByUserCategory.put("Regular", 0);
            countByUserCategory.put("Student", 0);
            countByUserCategory.put("Senior", 0);
        }
        
        return countByUserCategory;
    }
    
    /**
     * Calculate total revenue for a given date range
     * 
     * @param startDate Start of the date range
     * @param endDate End of the date range
     * @return Total revenue for the specified date range
     */
    public double getTotalRevenue(Date startDate, Date endDate) {
        BigDecimal totalRevenue = calculateRevenueByDateRange(startDate, endDate);
        return totalRevenue.doubleValue();
    }

    /**
     * Get all ticket purchases in the system (for admin report)
     * @return List of all ticket purchases
     */
    public List<TicketPurchase> getAllTicketPurchases() {
        List<TicketPurchase> purchases = new ArrayList<>();
        String sql = "SELECT * FROM ticket_purchases ORDER BY purchase_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    TicketPurchase purchase = mapResultSetToTicketPurchase(rs);
                    // Load associated trip
                    Trip trip = tripDAO.getTripById(purchase.getTripId());
                    purchase.setTrip(trip);
                    purchases.add(purchase);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return purchases;
    }
}
