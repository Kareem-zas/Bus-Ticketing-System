package com.lyvo.controller.admin;

import com.lyvo.dao.TicketPurchasesDAO;
import com.lyvo.model.TicketPurchase;
import com.lyvo.model.TicketPurchase.TicketType;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet for handling admin reporting functionality.
 * Displays reports for ticket sales based on different criteria.
 */
@WebServlet("/admin/reports")
public class ReportsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private TicketPurchasesDAO ticketPurchaseDAO;
    
    @Override
    public void init() {
        ticketPurchaseDAO = new TicketPurchasesDAO();
    }
    
    /**
     * GET request handler for displaying reports page with filters
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Default to showing data for the last 30 days
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date endDate = new Date(); // Current date
        
        // Calculate date 30 days ago as default start date
        Date startDate = new Date(endDate.getTime() - 30L * 24 * 60 * 60 * 1000);
        
        String reportType = request.getParameter("reportType");
        String ticketTypeParam = request.getParameter("ticketType");
        String userCategoryParam = request.getParameter("userCategory");
        String startDateParam = request.getParameter("startDate");
        String endDateParam = request.getParameter("endDate");
        
        // If date parameters are provided, parse them
        try {
            if (startDateParam != null && !startDateParam.isEmpty()) {
                startDate = dateFormat.parse(startDateParam);
            }
            
            if (endDateParam != null && !endDateParam.isEmpty()) {
                endDate = dateFormat.parse(endDateParam);
                // Set time to end of day for the end date
                endDate.setTime(endDate.getTime() + 23 * 60 * 60 * 1000 + 59 * 60 * 1000 + 59 * 1000);
            }
        } catch (ParseException e) {
            request.getSession().setAttribute("error", "Invalid date format. Please use YYYY-MM-DD format.");
            response.sendRedirect(request.getContextPath() + "/admin/reports");
            return;
        }
        
        // Set date parameters for the view
        request.setAttribute("startDate", dateFormat.format(startDate));
        request.setAttribute("endDate", dateFormat.format(endDate));
        
        // Generate reports based on the filter parameters
        if (reportType == null || "all".equals(reportType)) {
            // If reportType is 'all', show all purchases (admin view)
            if (reportType != null && reportType.equals("all")) {
                List<TicketPurchase> allPurchases = ticketPurchaseDAO.getAllTicketPurchases();
                request.setAttribute("purchases", allPurchases);
                request.setAttribute("reportTitle", "All Ticket Purchases (Admin View)");
            } else {
                // Default aggregated reports
                generateDefaultReports(request, startDate, endDate);
            }
        } else if ("ticketType".equals(reportType) && ticketTypeParam != null) {
            // Filter by ticket type
            try {
                TicketType ticketType = TicketType.valueOf(ticketTypeParam);
                List<TicketPurchase> purchases = ticketPurchaseDAO.getTicketPurchasesByTicketType(ticketType);
                request.setAttribute("purchases", purchases);
                request.setAttribute("selectedTicketType", ticketTypeParam);
                request.setAttribute("reportTitle", "Tickets Sales by Type: " + ticketType.getDisplayValue());
            } catch (IllegalArgumentException e) {
                request.getSession().setAttribute("error", "Invalid ticket type specified.");
            }
        } else if ("userCategory".equals(reportType) && userCategoryParam != null) {
            // Filter by user category
            List<TicketPurchase> purchases = ticketPurchaseDAO.getTicketPurchasesByUserCategory(userCategoryParam);
            request.setAttribute("purchases", purchases);
            request.setAttribute("selectedUserCategory", userCategoryParam);
            request.setAttribute("reportTitle", "Ticket Sales by User Category: " + userCategoryParam);
        } else if ("dateRange".equals(reportType)) {
            // Filter by date range only
            List<TicketPurchase> purchases = ticketPurchaseDAO.getTicketPurchasesByDateRange(startDate, endDate);
            request.setAttribute("purchases", purchases);
            request.setAttribute("reportTitle", "Ticket Sales from " + dateFormat.format(startDate) + 
                                              " to " + dateFormat.format(endDate));
        }
        
        // Get total revenue for the selected date range
        double totalRevenue = ticketPurchaseDAO.getTotalRevenue(startDate, endDate);
        request.setAttribute("totalRevenue", totalRevenue);
        
        // Forward to the reports JSP page
        request.getRequestDispatcher("/WEB-INF/views/admin/reports.jsp").forward(request, response);
    }
    
    /**
     * Generate the default aggregated reports
     */
    private void generateDefaultReports(HttpServletRequest request, Date startDate, Date endDate) {
        // Get purchases in the date range for the detailed view
        List<TicketPurchase> purchases = ticketPurchaseDAO.getTicketPurchasesByDateRange(startDate, endDate);
        request.setAttribute("purchases", purchases);
        
        // Get the aggregated ticket type counts
        Map<String, Integer> ticketTypeCounts = ticketPurchaseDAO.countPurchasesByTicketType();
        request.setAttribute("ticketTypeCounts", ticketTypeCounts);
        
        // Get the aggregated user category counts
        Map<String, Integer> userCategoryCounts = ticketPurchaseDAO.countPurchasesByUserCategory();
        request.setAttribute("userCategoryCounts", userCategoryCounts);
        
        // Get purchase counts by date
        Map<String, Integer> purchasesByDate = ticketPurchaseDAO.countPurchasesByDate();
        request.setAttribute("purchasesByDate", purchasesByDate);
        
        // Set a default report title
        request.setAttribute("reportTitle", "Ticket Sales Summary");
    }
}
