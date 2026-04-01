package com.lyvo.controller;

import com.lyvo.singelton.FareConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * Example servlet that shows how to use the FareConfig singleton
 */
@WebServlet(name = "FareConfigTestServlet", value = "/fare-config-test")
public class FareConfigTestServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        
        // Get the FareConfig singleton instance
        FareConfig fareConfig = FareConfig.getInstance();
        
        // Get base fares for different travel types
        double cityFare = fareConfig.getBaseFare("CITY");
        double intercityFare = fareConfig.getBaseFare("INTER_CITY");
        
        // Get discount rates
        double studentDiscount = fareConfig.getDiscount("STUDENT");
        double seniorDiscount = fareConfig.getDiscount("SENIOR");
        double groupDiscount = fareConfig.getDiscount("GROUP");
        
        // Calculate discounted fares
        double cityFareWithStudentDiscount = fareConfig.calculateDiscountedFare(cityFare, "STUDENT");
        double intercityFareWithSeniorDiscount = fareConfig.calculateDiscountedFare(intercityFare, "SENIOR");
        
        // Output the information
        out.println("<html><body>");
        out.println("<h1>Fare Configuration Information</h1>");
        
        out.println("<h2>Base Fares:</h2>");
        out.println("<p>City Travel: $" + String.format("%.2f", cityFare) + "</p>");
        out.println("<p>Inter-City Travel: $" + String.format("%.2f", intercityFare) + "</p>");
        
        out.println("<h2>Discount Percentages:</h2>");
        out.println("<p>Student Discount: " + String.format("%.1f%%", studentDiscount * 100) + "</p>");
        out.println("<p>Senior Discount: " + String.format("%.1f%%", seniorDiscount * 100) + "</p>");
        out.println("<p>Group Discount: " + String.format("%.1f%%", groupDiscount * 100) + "</p>");
        
        out.println("<h2>Sample Discounted Fares:</h2>");
        out.println("<p>City fare with student discount: $" + String.format("%.2f", cityFareWithStudentDiscount) + "</p>");
        out.println("<p>Inter-city fare with senior discount: $" + String.format("%.2f", intercityFareWithSeniorDiscount) + "</p>");
        
        out.println("</body></html>");
    }
}
