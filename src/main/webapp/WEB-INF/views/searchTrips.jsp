<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Lyvo - Search Trips</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/4.7.0/css/font-awesome.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/searchTrips.css">
</head>
<body>
    <!-- Include header -->
    <jsp:include page="/WEB-INF/views/headers/passengersHeader.jsp" />
    
    <div class="container">
        <h1>Search Available Trips</h1>
        
        <!-- Display error message if any -->
        <c:if test="${not empty error}">
            <div class="error-message">
                ${error}
            </div>
        </c:if>
        
        <!-- Search form -->
        <form action="${pageContext.request.contextPath}/trips/search" method="post">
            <div class="form-group">
                <label for="origin">Origin:</label>
                <input type="text" id="origin" name="origin" required placeholder="Enter departure city">
            </div>
            
            <div class="form-group">
                <label for="destination">Destination:</label>
                <input type="text" id="destination" name="destination" required placeholder="Enter arrival city">
            </div>
            
            <div class="form-group">
                <label for="travelType">Travel Type:</label>
                <select id="travelType" name="travelType">
                    <option value="">-- Any --</option>
                    <option value="City">City</option>
                    <option value="Inter-City">Inter-City</option>
                </select>
            </div>
            
            <div class="form-group">
                <label for="travelDate">Travel Date:</label>
                <input type="date" id="travelDate" name="travelDate" required>
            </div>
            
            <div class="form-group">
                <button type="submit">Search Trips</button>
            </div>
        </form>
        
        <!-- Message to direct users to search -->
        <c:if test="${empty searched}">
            <div class="search-instructions">
                <p>Enter your travel details above to find available trips.</p>
            </div>
        </c:if>
        
        <!-- Redirect message if coming back from search -->
        <c:if test="${not empty searched && empty trips}">
            <div class="search-message">
                <p>No trips found matching your search criteria. Please try different parameters.</p>
            </div>
        </c:if>
    </div>
    
    <!-- Include footer -->
    <jsp:include page="/WEB-INF/views/headers/footer.jsp" />
</body>
</html>