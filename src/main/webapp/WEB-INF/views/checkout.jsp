<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>Lyvo - Confirm Purchase</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/4.7.0/css/font-awesome.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/checkout.css">
</head>
<body>
    <!-- Include header -->
    <jsp:include page="/WEB-INF/views/headers/passengersHeader.jsp" />
    
    <div class="container">
        <h1>Confirm Your Purchase</h1>
        

        
        <div class="checkout-panel">
            <div class="checkout-header">
                <span>Complete Your Booking</span>
                <span>Ticket #<fmt:formatDate value="<%= new java.util.Date() %>" pattern="yyyyMMdd"/>-${trip.tripId}</span>
            </div>
            
            <!-- Order Summary -->
            <div class="order-summary">
                <h3>Order Summary</h3>
                
                <div class="order-item">
                    <span class="item-label">Trip:</span>
                    <span class="item-value">${trip.origin} to ${trip.destination}</span>
                </div>
                
                <div class="order-item">
                    <span class="item-label">Departure:</span>
                    <span class="item-value">
                        <fmt:formatDate value="${trip.departureTime}" pattern="dd MMM yyyy, HH:mm" />
                    </span>
                </div>
                
                <div class="order-item">
                    <span class="item-label">Arrival:</span>
                    <span class="item-value">
                        <fmt:formatDate value="${trip.arrivalTime}" pattern="dd MMM yyyy, HH:mm" />
                    </span>
                </div>
                
                <div class="order-item">
                    <span class="item-label">Travel Type:</span>
                    <span class="item-value">${trip.travelType.value}</span>
                </div>
                
                <div class="order-item">
                    <span class="item-label">Ticket Type:</span>
                    <span class="item-value">${ticketType}</span>
                </div>
                
                <div class="order-total">
                    <span class="total-label">Total:</span>
                    <span class="total-value">$<fmt:formatNumber value="${ticketPrice}" pattern="#,##0.00"/></span>
                </div>
            </div>
            
            <!-- Simplified Checkout Form -->
            <form action="${pageContext.request.contextPath}/payment/checkout" method="post" class="payment-form">
                <input type="hidden" name="paymentMethod" value="direct">
                
                <div class="confirmation-message">
                    <p>Click the button below to confirm your ticket purchase.</p>
                    <p class="price-highlight">You will be charged $<fmt:formatNumber value="${ticketPrice}" pattern="#,##0.00"/> for this ticket.</p>
                </div>
                
                <style>
                    .confirmation-message {
                        text-align: center;
                        padding: 20px;
                        margin-bottom: 20px;
                        background-color: #f8f9fa;
                        border-radius: 8px;
                        border: 1px solid #e9ecef;
                    }
                    
                    .price-highlight {
                        font-size: 1.2em;
                        font-weight: bold;
                        color: #28a745;
                        margin-top: 10px;
                    }
                    
                    .btn {
                        padding: 10px 20px;
                        font-size: 16px;
                    }
                </style>
                
                <div class="form-actions">
                    <a href="${pageContext.request.contextPath}/trips/details?tripId=${trip.tripId}" class="btn btn-secondary">
                        <i class="fa fa-arrow-left"></i> Back
                    </a>
                    <button type="submit" class="btn" style="background-color: #28a745; color: white; font-weight: bold;">
                        <i class="fa fa-check-circle"></i> Confirm Purchase
                    </button>
                </div>
            </form>
        </div>
    </div>
    
    <!-- No JavaScript needed for simplified checkout -->
    
    <!-- Include footer -->
    <jsp:include page="/WEB-INF/views/headers/footer.jsp" />
</body>
</html>
