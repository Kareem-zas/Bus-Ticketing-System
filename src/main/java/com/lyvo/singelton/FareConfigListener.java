package com.lyvo.singelton;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * Application listener to initialize the FareConfig singleton
 * when the application starts.
 */
@WebListener
public class FareConfigListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        // Get the singleton instance and initialize it with context parameters
        FareConfig fareConfig = FareConfig.getInstance();
        
        // Convert existing context parameters to the format expected by FareConfig
        mapLegacyConfigToSingleton(sce);
        
        // Initialize with mapped parameters
        fareConfig.initialize(sce.getServletContext());
        
        System.out.println("FareConfig singleton initialized successfully");
    }
    
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // Cleanup if needed
        FareConfig.reset();
    }
    
    /**
     * Map legacy configuration parameters to the new format expected by FareConfig
     * @param sce ServletContextEvent containing the context
     */
    private void mapLegacyConfigToSingleton(ServletContextEvent sce) {
        // Get the servlet context
        var context = sce.getServletContext();
        
        // Map the base fares from existing configuration to new parameter names
        String cityFare = context.getInitParameter("fare.city.one_trip");
        String intercityFare = context.getInitParameter("fare.inter_city.one_trip");
        
        // Map the discount percentages and convert from integer to decimal
        String studentDiscountStr = context.getInitParameter("discount.student");
        String seniorDiscountStr = context.getInitParameter("discount.senior");
        String eveningDiscountStr = context.getInitParameter("discount.evening");
        
        // Set these as new parameters with the names FareConfig expects
        context.setInitParameter("base_fare_city", cityFare);
        context.setInitParameter("base_fare_intercity", intercityFare);
        
        // Convert percentage (e.g., 20) to decimal (0.2)
        if (studentDiscountStr != null) {
            double studentDiscount = Double.parseDouble(studentDiscountStr) / 100.0;
            context.setInitParameter("discount_student", String.valueOf(studentDiscount));
        }
        
        if (seniorDiscountStr != null) {
            double seniorDiscount = Double.parseDouble(seniorDiscountStr) / 100.0;
            context.setInitParameter("discount_senior", String.valueOf(seniorDiscount));
        }
        
        // Map evening discount to group discount (as an example)
        if (eveningDiscountStr != null) {
            double eveningDiscount = Double.parseDouble(eveningDiscountStr) / 100.0;
            context.setInitParameter("discount_group", String.valueOf(eveningDiscount));
        }
    }
}
