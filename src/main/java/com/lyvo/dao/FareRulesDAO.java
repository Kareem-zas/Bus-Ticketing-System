package com.lyvo.dao;

import com.lyvo.jdbc.DBConnection;
import com.lyvo.model.FareRules;
import com.lyvo.model.FareRules.TicketType;
import com.lyvo.model.FareRules.TravelType;
import com.lyvo.model.FareRules.UserCategory;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for fare_rules table.
 * Handles database operations related to fare rules.
 */
public class FareRulesDAO {
    
    // SQL query constants
    private static final String INSERT_FARE_RULE = "INSERT INTO fare_rules (travel_type, ticket_type, base_fare, user_category, user_discount_percent, evening_discount_percent) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SELECT_FARE_RULE_BY_ID = "SELECT * FROM fare_rules WHERE id = ?";
    private static final String SELECT_ALL_FARE_RULES = "SELECT * FROM fare_rules";
    private static final String UPDATE_FARE_RULE = "UPDATE fare_rules SET travel_type = ?, ticket_type = ?, base_fare = ?, user_category = ?, user_discount_percent = ?, evening_discount_percent = ? WHERE id = ?";
    private static final String DELETE_FARE_RULE = "DELETE FROM fare_rules WHERE id = ?";
    private static final String SELECT_FARE_RULE_BY_CRITERIA = "SELECT * FROM fare_rules WHERE travel_type = ? AND ticket_type = ? AND user_category = ?";
    private static final String SELECT_BASE_FARE = "SELECT base_fare FROM fare_rules WHERE travel_type = ? AND ticket_type = ? AND user_category = ?";
    
    /**
     * Add a new fare rule to the database
     * 
     * @param fareRule The fare rule to add
     * @return The fare rule with generated ID if successful, null otherwise
     */
    public FareRules addFareRule(FareRules fareRule) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_FARE_RULE, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, fareRule.getTravelType().getValue());
            stmt.setString(2, fareRule.getTicketType().getValue());
            stmt.setBigDecimal(3, fareRule.getBaseFare());
            stmt.setString(4, fareRule.getUserCategory().getValue());
            stmt.setInt(5, fareRule.getUserDiscountPercent());
            stmt.setInt(6, fareRule.getEveningDiscountPercent());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        fareRule.setId(generatedKeys.getInt(1));
                        return fareRule;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating fare rule: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Get a fare rule by ID
     * 
     * @param id The ID of the fare rule to retrieve
     * @return The fare rule if found, null otherwise
     */
    public FareRules getFareRuleById(int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_FARE_RULE_BY_ID)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return extractFareRuleFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving fare rule: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Get all fare rules from the database
     * 
     * @return List of all fare rules
     */
    public List<FareRules> getAllFareRules() {
        List<FareRules> fareRulesList = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SELECT_ALL_FARE_RULES)) {
            
            while (rs.next()) {
                FareRules fareRule = extractFareRuleFromResultSet(rs);
                fareRulesList.add(fareRule);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all fare rules: " + e.getMessage());
        }
        
        return fareRulesList;
    }
    
    /**
     * Update an existing fare rule
     * 
     * @param fareRule The fare rule to update
     * @return true if successful, false otherwise
     */
    public boolean updateFareRule(FareRules fareRule) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_FARE_RULE)) {
            
            stmt.setString(1, fareRule.getTravelType().getValue());
            stmt.setString(2, fareRule.getTicketType().getValue());
            stmt.setBigDecimal(3, fareRule.getBaseFare());
            stmt.setString(4, fareRule.getUserCategory().getValue());
            stmt.setInt(5, fareRule.getUserDiscountPercent());
            stmt.setInt(6, fareRule.getEveningDiscountPercent());
            stmt.setInt(7, fareRule.getId());
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error updating fare rule: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Delete a fare rule by ID
     * 
     * @param id The ID of the fare rule to delete
     * @return true if successful, false otherwise
     */
    public boolean deleteFareRule(int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_FARE_RULE)) {
            
            stmt.setInt(1, id);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting fare rule: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Find a fare rule by travel type, ticket type, and user category
     * 
     * @param travelType The travel type
     * @param ticketType The ticket type
     * @param userCategory The user category
     * @return The matching fare rule if found, null otherwise
     */
    public FareRules getFareRuleByCriteria(TravelType travelType, TicketType ticketType, UserCategory userCategory) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_FARE_RULE_BY_CRITERIA)) {
            
            stmt.setString(1, travelType.getValue());
            stmt.setString(2, ticketType.getValue());
            stmt.setString(3, userCategory.getValue());
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return extractFareRuleFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding fare rule by criteria: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Get the base fare for a specific travel type, ticket type, and user category
     * 
     * @param travelType The travel type
     * @param ticketType The ticket type
     * @param userCategory The user category
     * @return The base fare if found, null otherwise
     */
    public BigDecimal getBaseFare(TravelType travelType, TicketType ticketType, UserCategory userCategory) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BASE_FARE)) {
            
            stmt.setString(1, travelType.getValue());
            stmt.setString(2, ticketType.getValue());
            stmt.setString(3, userCategory.getValue());
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("base_fare");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving base fare: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Calculate the total fare for a trip with applicable discounts
     * 
     * @param travelType The travel type
     * @param ticketType The ticket type
     * @param userCategory The user category
     * @param isEveningTime Whether the trip is during evening hours
     * @return The calculated fare with discounts applied
     */
    public BigDecimal calculateFare(TravelType travelType, TicketType ticketType, UserCategory userCategory, boolean isEveningTime) {
        FareRules fareRule = getFareRuleByCriteria(travelType, ticketType, userCategory);
        if (fareRule != null) {
            return fareRule.calculateDiscountedFare(isEveningTime);
        }
        return null;
    }
    
    /**
     * Helper method to extract a FareRules object from a ResultSet
     * 
     * @param rs The ResultSet to extract from
     * @return The extracted FareRules object
     * @throws SQLException if a database access error occurs
     */
    private FareRules extractFareRuleFromResultSet(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        TravelType travelType = TravelType.fromString(rs.getString("travel_type"));
        TicketType ticketType = TicketType.fromString(rs.getString("ticket_type"));
        BigDecimal baseFare = rs.getBigDecimal("base_fare");
        UserCategory userCategory = UserCategory.fromString(rs.getString("user_category"));
        int userDiscountPercent = rs.getInt("user_discount_percent");
        int eveningDiscountPercent = rs.getInt("evening_discount_percent");
        
        return new FareRules(id, travelType, ticketType, baseFare, userCategory, userDiscountPercent, eveningDiscountPercent);
    }
}
