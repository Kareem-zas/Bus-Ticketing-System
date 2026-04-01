package com.lyvo.controller.admin;

import com.lyvo.dao.FareRulesDAO;
import com.lyvo.model.FareRules;
import com.lyvo.model.FareRules.TicketType;
import com.lyvo.model.FareRules.TravelType;
import com.lyvo.model.FareRules.UserCategory;
import com.lyvo.singleton.FareConfig;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * Admin servlet to configure fare rules:
 * - Set base fares for different travel and ticket types
 * - Set discounts for different user categories
 * - Set evening discounts
 */
@WebServlet("/admin/fare-rules")
public class FareRulesConfigServlet extends HttpServlet {
    
    private final FareRulesDAO fareRulesDAO = new FareRulesDAO();
    private final FareConfig fareConfig = FareConfig.getInstance();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Get all fare rules from DB
        List<FareRules> fareRulesList = fareRulesDAO.getAllFareRules();
        request.setAttribute("fareRules", fareRulesList);
        
        // Check for action parameter
        String action = request.getParameter("action");
        
        // Handle different actions
        if (action != null) {
            switch (action) {
                case "edit":
                    showEditForm(request, response);
                    return;
                case "add":
                    showAddForm(request, response);
                    return;
                case "delete":
                    deleteRule(request, response);
                    return;
                default:
                    break;
            }
        }
        
        // Default: show the main page with all rules
        request.getRequestDispatcher("/WEB-INF/views/admin/manageFareRules.jsp").forward(request, response);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        
        if (action == null) {
            response.sendRedirect(request.getContextPath() + "/admin/fare-rules");
            return;
        }
        
        try {
            switch (action) {
                case "add":
                    addFareRule(request, response);
                    break;
                case "update":
                    updateFareRule(request, response);
                    break;
                default:
                    response.sendRedirect(request.getContextPath() + "/admin/fare-rules");
                    break;
            }
        } catch (Exception e) {
            request.setAttribute("error", "Error: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/admin/manageFareRules.jsp").forward(request, response);
        }
    }
    
    /**
     * Show the form to edit an existing fare rule
     */
    private void showEditForm(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            FareRules fareRule = fareRulesDAO.getFareRuleById(id);
            
            if (fareRule == null) {
                request.setAttribute("error", "Fare rule not found");
                request.getRequestDispatcher("/WEB-INF/views/admin/manageFareRules.jsp").forward(request, response);
                return;
            }
            
            request.setAttribute("fareRule", fareRule);
            request.setAttribute("travelTypes", TravelType.values());
            request.setAttribute("ticketTypes", TicketType.values());
            request.setAttribute("userCategories", UserCategory.values());
            request.setAttribute("editMode", true);
            request.getRequestDispatcher("/WEB-INF/views/admin/manageFareRules.jsp").forward(request, response);
            
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid ID format");
            response.sendRedirect(request.getContextPath() + "/admin/fare-rules");
        }
    }
    
    /**
     * Show the form to add a new fare rule
     */
    private void showAddForm(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setAttribute("travelTypes", TravelType.values());
        request.setAttribute("ticketTypes", TicketType.values());
        request.setAttribute("userCategories", UserCategory.values());
        request.setAttribute("addMode", true);
        request.getRequestDispatcher("/WEB-INF/views/admin/manageFareRules.jsp").forward(request, response);
    }
    
    /**
     * Add a new fare rule to the database
     */
    private void addFareRule(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        try {
            // Parse parameters
            String travelTypeStr = request.getParameter("travelType");
            String ticketTypeStr = request.getParameter("ticketType");
            String baseFareStr = request.getParameter("baseFare");
            String userCategoryStr = request.getParameter("userCategory");
            String userDiscountStr = request.getParameter("userDiscount");
            String eveningDiscountStr = request.getParameter("eveningDiscount");
            
            // Validate and parse values
            TravelType travelType = TravelType.fromString(travelTypeStr);
            TicketType ticketType = TicketType.fromString(ticketTypeStr);
            UserCategory userCategory = UserCategory.fromString(userCategoryStr);
            BigDecimal baseFare = new BigDecimal(baseFareStr);
            int userDiscount = Integer.parseInt(userDiscountStr);
            int eveningDiscount = Integer.parseInt(eveningDiscountStr);
            
            // Create and add the fare rule
            FareRules fareRule = new FareRules();
            fareRule.setTravelType(travelType);
            fareRule.setTicketType(ticketType);
            fareRule.setBaseFare(baseFare);
            fareRule.setUserCategory(userCategory);
            fareRule.setUserDiscountPercent(userDiscount);
            fareRule.setEveningDiscountPercent(eveningDiscount);
            
            FareRules added = fareRulesDAO.addFareRule(fareRule);
            
            if (added != null) {
                // Refresh the fare config to load new values
                fareConfig.reloadFromDatabase();
                request.getSession().setAttribute("message", "Fare rule added successfully");
            } else {
                request.getSession().setAttribute("error", "Failed to add fare rule");
            }
            
            response.sendRedirect(request.getContextPath() + "/admin/fare-rules");
            
        } catch (Exception e) {
            request.setAttribute("error", "Error: " + e.getMessage());
            showAddForm(request, response);
        }
    }
    
    /**
     * Update an existing fare rule
     */
    private void updateFareRule(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        try {
            // Parse parameters
            int id = Integer.parseInt(request.getParameter("id"));
            String travelTypeStr = request.getParameter("travelType");
            String ticketTypeStr = request.getParameter("ticketType");
            String baseFareStr = request.getParameter("baseFare");
            String userCategoryStr = request.getParameter("userCategory");
            String userDiscountStr = request.getParameter("userDiscount");
            String eveningDiscountStr = request.getParameter("eveningDiscount");
            
            // Validate and parse values
            TravelType travelType = TravelType.fromString(travelTypeStr);
            TicketType ticketType = TicketType.fromString(ticketTypeStr);
            UserCategory userCategory = UserCategory.fromString(userCategoryStr);
            BigDecimal baseFare = new BigDecimal(baseFareStr);
            int userDiscount = Integer.parseInt(userDiscountStr);
            int eveningDiscount = Integer.parseInt(eveningDiscountStr);
            
            // Create and update the fare rule
            FareRules fareRule = new FareRules();
            fareRule.setId(id);
            fareRule.setTravelType(travelType);
            fareRule.setTicketType(ticketType);
            fareRule.setBaseFare(baseFare);
            fareRule.setUserCategory(userCategory);
            fareRule.setUserDiscountPercent(userDiscount);
            fareRule.setEveningDiscountPercent(eveningDiscount);
            
            boolean updated = fareRulesDAO.updateFareRule(fareRule);
            
            if (updated) {
                // Refresh the fare config to load new values
                fareConfig.reloadFromDatabase();
                request.getSession().setAttribute("message", "Fare rule updated successfully");
            } else {
                request.getSession().setAttribute("error", "Failed to update fare rule");
            }
            
            response.sendRedirect(request.getContextPath() + "/admin/fare-rules");
            
        } catch (Exception e) {
            request.setAttribute("error", "Error: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/admin/manageFareRules.jsp").forward(request, response);
        }
    }
    
    /**
     * Delete a fare rule
     */
    private void deleteRule(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            boolean deleted = fareRulesDAO.deleteFareRule(id);
            
            if (deleted) {
                // Refresh the fare config to reflect changes
                fareConfig.reloadFromDatabase();
                request.getSession().setAttribute("message", "Fare rule deleted successfully");
            } else {
                request.getSession().setAttribute("error", "Failed to delete fare rule");
            }
            
        } catch (NumberFormatException e) {
            request.getSession().setAttribute("error", "Invalid ID format");
        }
        
        response.sendRedirect(request.getContextPath() + "/admin/fare-rules");
    }
}
