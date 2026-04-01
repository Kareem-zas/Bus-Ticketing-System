<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Lyvo - Fare Estimation</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/fareEstimate.css">
</head>
<body>
    <!-- Include header -->
    <jsp:include page="/WEB-INF/views/headers/passengersHeader.jsp" />
    
    <div class="container">
        <h1>Estimate Your Fare</h1>
        
        <!-- Display error message if any -->
        <c:if test="${not empty error}">
            <div class="error-message">
                ${error}
            </div>
        </c:if>
        
        <div class="flex-container">
            <!-- Fare Estimation Form -->
            <div class="form-section">
                <form action="${pageContext.request.contextPath}/fares/estimate" method="post">
                    <div class="form-group">
                        <label for="travelType">Travel Type:</label>
                        <select id="travelType" name="travelType" required>
                            <option value="">-- Select Travel Type --</option>
                            <option value="City">City</option>
                            <option value="Inter-City">Inter-City</option>
                        </select>
                    </div>
            
            <div class="form-group">
                <label for="ticketType">Ticket Type:</label>
                <select id="ticketType" name="ticketType" required>
                    <option value="">-- Select Ticket Type --</option>
                    <option value="One-Trip">One-Trip</option>
                    <option value="Daily Pass">Daily Pass</option>
                    <option value="Weekly Pass">Weekly Pass</option>
                    <option value="Monthly Pass">Monthly Pass</option>
                </select>
            </div>
            
            <div class="form-group">
                <label for="userCategory">User Category:</label>
                <select id="userCategory" name="userCategory" required>
                    <option value="Regular">Regular</option>
                    <option value="Student">Student</option>
                    <option value="Senior">Senior</option>
                </select>
            </div>
            
            <div class="form-group">
                <label for="travelTime">Travel Time (for evening discount):</label>
                <input type="time" id="travelTime" name="travelTime">
                <small>* Evening discount (15%) applies after 7:00 PM for One-Trip tickets</small>
            </div>
            
                    <div class="form-group">
                        <button type="submit">Calculate Fare</button>
                    </div>
                </form>
            </div>
            
            <!-- Display results if available -->
            <div class="result-section">
                <c:if test="${not empty baseFare}">
                    <div class="result-container">
                        <h2>Fare Estimation Results</h2>
                        
                        <div class="result-item">
                            <span class="result-label">Base Fare:</span>
                            <span class="result-value">$${baseFare}</span>
                        </div>
                
                <c:if test="${not empty userDiscount}">
                    <div class="result-item">
                        <span class="result-label">User Discount:</span>
                        <span class="discount">-${userDiscount}%</span>
                    </div>
                </c:if>
                
                <c:if test="${not empty eveningDiscount}">
                    <div class="result-item">
                        <span class="result-label">Evening Discount:</span>
                        <span class="discount">-${eveningDiscount}%</span>
                    </div>
                </c:if>
                
                        <hr>
                        
                        <div class="result-item">
                            <span class="result-label">Final Fare:</span>
                            <span class="result-value" style="font-size: 1.2em; font-weight: bold;">$${estimatedFare}</span>
                        </div>
                    </div>
                </c:if>
                <c:if test="${empty baseFare}">
                    <div class="no-result">
                        <p>Enter your information and click "Calculate Fare" to see fare estimates</p>
                    </div>
                </c:if>
            </div>
        </div>
    </div>
    
    <!-- Include footer -->
    <jsp:include page="/WEB-INF/views/headers/footer.jsp" />
</body>
</html>