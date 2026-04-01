package com.lyvo.dao;

import com.lyvo.jdbc.DBConnection;
import com.lyvo.model.TicketPurchase;
import com.lyvo.model.TicketPurchase.TicketType;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Data Access Object for ticket_purchases table.
 * Handles database operations related to ticket purchases and report generation.
 */
public class TicketPurchaseDAO {
    
    // SQL query constants
    private static final String SELECT_ALL_TICKET_PURCHASES = "SELECT * FROM ticket_purchases ORDER BY purchase_date DESC";
    private static final String SELECT_PURCHASES_BY_DATE_RANGE = 
            "SELECT * FROM ticket_purchases WHERE purchase_date BETWEEN ? AND ? ORDER BY purchase_date DESC";
    private static final String SELECT_PURCHASES_BY_TICKET_TYPE = 
            "SELECT * FROM ticket_purchases WHERE ticket_type = ? ORDER BY purchase_date DESC";
    private static final String SELECT_PURCHASES_BY_USER_CATEGORY = 
            "SELECT tp.* FROM ticket_purchases tp " +
            "JOIN users u ON tp.user_id = u.user_id " +
            "WHERE u.user_category = ? ORDER BY tp.purchase_date DESC";
    private static final String COUNT_PURCHASES_BY_DATE = 
            "SELECT COUNT(*) FROM ticket_purchases WHERE DATE(purchase_date) = ?";
    private static final String COUNT_PURCHASES_BY_TICKET_TYPE = 
            "SELECT ticket_type, COUNT(*) as count FROM ticket_purchases GROUP BY ticket_type";
    private static final String COUNT_PURCHASES_BY_USER_CATEGORY = 
            "SELECT u.user_category, COUNT(*) as count " +
            "FROM ticket_purchases tp " +
            "JOIN users u ON tp.user_id = u.user_id " +
            "GROUP BY u.user_category";
    private static final String SUM_REVENUE_BY_DATE_RANGE = 
            "SELECT SUM(total_fare) FROM ticket_purchases WHERE purchase_date BETWEEN ? AND ?";
    
    /**
     * Get all ticket purchases from the database
     * 
     * @return List of ticket purchases
     */
    public List<TicketPurchase> getAllTicketPurchases() {
        List<TicketPurchase> purchases = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SELECT_ALL_TICKET_PURCHASES)) {
            
            while (rs.next()) {
                purchases.add(mapResultSetToTicketPurchase(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching ticket purchases: " + e.getMessage());
        }
        
        return purchases;
    }
    
    /**
     * Get ticket purchases by date range
     * 
     * @param startDate Start of the date range
     * @param endDate End of the date range
     * @return List of ticket purchases within the specified date range
     */
    public List<TicketPurchase> getTicketPurchasesByDateRange(java.util.Date startDate, java.util.Date endDate) {
        List<TicketPurchase> purchases = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_PURCHASES_BY_DATE_RANGE)) {
            
            stmt.setTimestamp(1, new Timestamp(startDate.getTime()));
            stmt.setTimestamp(2, new Timestamp(endDate.getTime()));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    purchases.add(mapResultSetToTicketPurchase(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching ticket purchases by date range: " + e.getMessage());
        }
        
        return purchases;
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
        
        List<TicketPurchase> allPurchases = getAllTicketPurchases();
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
                countByTicketType.put(ticketType, count);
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
                countByUserCategory.put(userCategory, count);
            }
            
        } catch (SQLException e) {
            System.err.println("Error counting ticket purchases by user category: " + e.getMessage());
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
    public double getTotalRevenue(java.util.Date startDate, java.util.Date endDate) {
        double totalRevenue = 0.0;
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SUM_REVENUE_BY_DATE_RANGE)) {
            
            stmt.setTimestamp(1, new Timestamp(startDate.getTime()));
            stmt.setTimestamp(2, new Timestamp(endDate.getTime()));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    totalRevenue = rs.getDouble(1);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error calculating total revenue: " + e.getMessage());
        }
        
        return totalRevenue;
    }
    
    /**
     * Maps a ResultSet to a TicketPurchase object
     * 
     * @param rs ResultSet from a query
     * @return A TicketPurchase object with data from the ResultSet
     * @throws SQLException If an SQL error occurs
     */
    private TicketPurchase mapResultSetToTicketPurchase(ResultSet rs) throws SQLException {
        TicketPurchase purchase = new TicketPurchase();
        purchase.setPurchaseId(rs.getInt("purchase_id"));
        purchase.setUserId(rs.getInt("user_id"));
        purchase.setTripId(rs.getInt("trip_id"));
        purchase.setTicketType(TicketType.valueOf(rs.getString("ticket_type")));
        purchase.setBaseFare(rs.getBigDecimal("base_fare"));
        purchase.setTotalFare(rs.getBigDecimal("total_fare"));
        purchase.setPurchaseDate(rs.getTimestamp("purchase_date"));
        
        return purchase;
    }
}
