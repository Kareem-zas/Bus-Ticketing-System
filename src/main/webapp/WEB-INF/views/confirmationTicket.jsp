<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>Lyvo - Booking Confirmation</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/4.7.0/css/font-awesome.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/checkout.css">
</head>
<body>
    <!-- Include header -->
    <jsp:include page="/WEB-INF/views/headers/passengersHeader.jsp" />
    
    <div class="container">
        <h1>Booking Confirmation</h1>
        
        <!-- Error message display if any -->
        <c:if test="${not empty error}">
            <div class="error-message">
                ${error}
            </div>
        </c:if>
        
        <div class="confirmation-icon">
            <i class="fa fa-check-circle"></i>
        </div>
        
        <div class="confirmation-message">
            Thank you for your booking!
        </div>
        
        <div class="ticket-details">
            <h3>Ticket Details</h3>
            
            <div class="ticket-row">
                <span>Ticket Number:</span>
                <span>#${ticket.ticketId}</span>
            </div>
            
            <div class="ticket-row">
                <span>From:</span>
                <span>${ticket.trip.origin}</span>
            </div>
            
            <div class="ticket-row">
                <span>To:</span>
                <span>${ticket.trip.destination}</span>
            </div>
            
            <div class="ticket-row">
                <span>Departure:</span>
                <span><fmt:formatDate value="${ticket.trip.departureTime}" pattern="dd MMM yyyy, HH:mm" /></span>
            </div>
            
            <div class="ticket-row">
                <span>Arrival:</span>
                <span><fmt:formatDate value="${ticket.trip.arrivalTime}" pattern="dd MMM yyyy, HH:mm" /></span>
            </div>
            
            <div class="ticket-row">
                <span>Trip Type:</span>
                <span>${ticket.travelType}</span>
            </div>
            
            <div class="ticket-row">
                <span>Ticket Type:</span>
                <span>${ticket.ticketType}</span>
            </div>
            
            <div class="ticket-row">
                <span>Price:</span>
                <span>$<fmt:formatNumber value="${ticket.price}" pattern="#,##0.00"/></span>
            </div>
            
            <div class="ticket-row">
                <span>Purchase Date:</span>
                <span><fmt:formatDate value="${ticket.purchaseTime}" pattern="dd MMM yyyy, HH:mm" /></span>
            </div>
        </div>
        
        <div class="form-actions">
            <a href="${pageContext.request.contextPath}/trips/search" class="btn btn-secondary">
                <i class="fa fa-search"></i> Search More Trips
            </a>
            <a href="#" onclick="window.print(); return false;" class="btn">
                <i class="fa fa-print"></i> Print Ticket
            </a>
            <a href="${pageContext.request.contextPath}/user/tickets" class="btn btn-primary">
                <i class="fa fa-list"></i> View All My Tickets
            </a>
        </div>
    </div>
    
    <!-- Include footer -->
    <jsp:include page="/WEB-INF/views/headers/footer.jsp" />
</body>
</html>
