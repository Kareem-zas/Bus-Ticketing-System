package com.lyvo.singleton;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * Application Lifecycle Listener implementation class FareConfigContextListener.
 * This listener initializes the FareConfig singleton when the web application starts.
 */
@WebListener
public class FareConfigContextListener implements ServletContextListener {

    /**
     * Called when the web application is started. This method initializes
     * the FareConfig singleton with parameters from the ServletContext.
     * 
     * @param sce The ServletContextEvent
     */
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();
        
        // Initialize the FareConfig singleton with servlet context parameters
        FareConfig fareConfig = FareConfig.getInstance();
        fareConfig.initialize(context);
    }

    /**
     * Called when the web application is being shutdown.
     * 
     * @param sce The ServletContextEvent
     */
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // Nothing to do here
    }
}
