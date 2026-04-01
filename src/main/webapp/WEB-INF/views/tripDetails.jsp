<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html>
<head>
    <title>Lyvo - Trip Details</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/4.7.0/css/font-awesome.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/tripDetails.css">
</head>
<body>
    <!-- Include header -->
    <jsp:include page="/WEB-INF/views/headers/passengersHeader.jsp" />
    
    <div class="container">
        <h1>Trip Details</h1>
        
        <!-- Error message display if any -->
        <c:if test="${not empty error}">
            <div class="error-message">
                ${error}
            </div>
        </c:if>
        
        <c:if test="${not empty trip}">
            <!-- Trip information card -->
            <div class="trip-card">
                <div class="trip-header">
                    <span class="trip-id">Trip #${trip.tripId}</span>
                    <span class="travel-type">${trip.travelType.value}</span>
                </div>
                
                <div class="trip-route">
                    <div class="origin">
                        <i class="fa fa-map-marker"></i>
                        <div class="location-details">
                            <span class="location-name">${trip.origin}</span>
                            <span class="time"><fmt:formatDate value="${trip.departureTime}" pattern="HH:mm" /></span>
                            <span class="date"><fmt:formatDate value="${trip.departureTime}" pattern="dd MMM yyyy" /></span>
                        </div>
                    </div>
                    
                    <div class="route-line">
                        <div class="line"></div>
                    </div>
                    
                    <div class="destination">
                        <i class="fa fa-flag-checkered"></i>
                        <div class="location-details">
                            <span class="location-name">${trip.destination}</span>
                            <span class="time"><fmt:formatDate value="${trip.arrivalTime}" pattern="HH:mm" /></span>
                            <span class="date"><fmt:formatDate value="${trip.arrivalTime}" pattern="dd MMM yyyy" /></span>
                        </div>
                    </div>
                </div>
                
                <div class="trip-info">
                    <div class="info-item">
                        <i class="fa fa-clock-o"></i>
                        <span class="info-label">Duration:</span>
                        <span class="info-value">
                            <%-- Calculate duration in hours and minutes --%>
                            <c:set var="durationMillis" value="${trip.arrivalTime.time - trip.departureTime.time}" />
                            <c:set var="durationHours" value="${Math.floor(durationMillis / 3600000)}" />
                            <c:set var="durationMinutes" value="${Math.floor((durationMillis % 3600000) / 60000)}" />
                            ${durationHours}h ${durationMinutes}m
                        </span>
                    </div>
                    
                    <div class="info-item">
                        <i class="fa fa-bus"></i>
                        <span class="info-label">Travel Type:</span>
                        <span class="info-value">${trip.travelType.value}</span>
                    </div>
                    
                    <div class="info-item">
                        <i class="fa fa-users"></i>
                        <span class="info-label">Available Seats:</span>
                        <span class="info-value">${trip.availableSeats} / ${trip.totalSeats}</span>
                    </div>
                </div>
                
                <!-- Booking Form -->
                <form action="${pageContext.request.contextPath}/trips/details" method="post" class="booking-form">
                    <input type="hidden" name="tripId" value="${trip.tripId}">
                    
                    <div class="form-group">
                        <label for="ticketType">Ticket Type:</label>
                        <select id="ticketType" name="ticketType" required onchange="updateFareDisplay()">
                            <c:forEach items="${fareEstimates}" var="entry">
                                <option value="${entry.key}" data-price="${entry.value}" 
                                        ${entry.key eq selectedTicketType ? 'selected' : ''}>
                                    ${fn:replace(fn:replace(entry.key, '_', ' '), 'PASS', 'Pass')}
                                    - $<fmt:formatNumber value="${entry.value}" pattern="#,##0.00"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    
                    <div class="form-group fare-estimate">
                        <div class="fare-details">
                            <h3>Fare Details</h3>
                            <div class="fare-row">
                                <span>Base fare:</span>
                                <span id="baseFare">$<fmt:formatNumber value="${fareEstimates[selectedTicketType != null ? selectedTicketType : 'ONE_TRIP']}" pattern="#,##0.00"/></span>
                            </div>
                            <div class="fare-row total-fare">
                                <span>Total fare:</span>
                                <span id="totalFare">$<fmt:formatNumber value="${fareEstimates[selectedTicketType != null ? selectedTicketType : 'ONE_TRIP']}" pattern="#,##0.00"/></span>
                            </div>
                            <c:if test="${empty sessionScope.userId}">
                                <div class="login-prompt">
                                    <p><i class="fa fa-info-circle"></i> <a href="${pageContext.request.contextPath}/auth/login">Login</a> to see if you qualify for discounts.</p>
                                </div>
                            </c:if>
                        </div>
                    </div>
                    
                    <script>
                        function updateFareDisplay() {
                            var select = document.getElementById('ticketType');
                            var selectedOption = select.options[select.selectedIndex];
                            var fare = selectedOption.getAttribute('data-price');
                            
                            document.getElementById('baseFare').textContent = '$' + parseFloat(fare).toFixed(2);
                            document.getElementById('totalFare').textContent = '$' + parseFloat(fare).toFixed(2);
                        }
                    </script>
                    
                    <div class="form-actions">
                        <a href="${pageContext.request.contextPath}/trips/search" class="btn-back">
                            <i class="fa fa-arrow-left"></i> Back to Results
                        </a>
                        <button type="submit" class="btn-book">
                            <i class="fa fa-ticket"></i> Book Now
                        </button>
                    </div>
                </form>
            </div>
        </c:if>
    </div>
    
    <!-- Include footer -->
    <jsp:include page="/WEB-INF/views/headers/footer.jsp" />
</body>
</html>
