<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>Lyvo - Trip Results</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/4.7.0/css/font-awesome.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/tripResults.css">
</head>
<body>
    <!-- Include header -->
    <jsp:include page="/WEB-INF/views/headers/passengersHeader.jsp" />
    
    <div class="container">
        <h1>Search Results</h1>
        
        <!-- Display search parameters -->
        <div class="search-params">
            <h3>Your Search</h3>
            <p><strong>From:</strong> ${param.origin}</p>
            <p><strong>To:</strong> ${param.destination}</p>
            <p><strong>Travel Type:</strong> ${empty param.travelType ? 'Any' : param.travelType}</p>
            <p><strong>Date:</strong> ${param.travelDate}</p>
        </div>
        
        <!-- Display search results -->
        <div class="search-results">
            <c:choose>
                <c:when test="${empty trips}">
                    <div class="no-results">
                        <h3>No Trips Found</h3>
                        <p>We couldn't find any trips matching your search criteria.</p>
                        <a href="${pageContext.request.contextPath}/trips/search" class="back-button">
                            <i class="fa fa-arrow-left"></i> Try Another Search
                        </a>
                    </div>
                </c:when>
                <c:otherwise>
                    <h2>Available Trips (${trips.size()} found)</h2>
                    <table class="trips-table">
                        <thead>
                            <tr>
                                <th>Origin</th>
                                <th>Destination</th>
                                <th>Travel Type</th>
                                <th>Departure</th>
                                <th>Arrival</th>
                                <th>Available Seats</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${trips}" var="trip">
                                <tr>
                                    <td>${trip.origin}</td>
                                    <td>${trip.destination}</td>
                                    <td>${trip.travelType.value}</td>
                                    <td>
                                        <fmt:formatDate value="${trip.departureTime}" pattern="yyyy-MM-dd HH:mm" />
                                    </td>
                                    <td>
                                        <fmt:formatDate value="${trip.arrivalTime}" pattern="yyyy-MM-dd HH:mm" />
                                    </td>
                                    <td>${trip.availableSeats} / ${trip.totalSeats}</td>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/trips/details?tripId=${trip.tripId}" 
                                           class="book-button">Book Now</a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </c:otherwise>
            </c:choose>
        </div>
        
        <div class="search-again">
            <a href="${pageContext.request.contextPath}/trips/search" class="back-button">
                <i class="fa fa-search"></i> New Search
            </a>
        </div>
    </div>
    
    <!-- Include footer -->
    <jsp:include page="/WEB-INF/views/headers/footer.jsp" />
</body>
</html>