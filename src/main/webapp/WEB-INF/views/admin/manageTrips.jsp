<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>Lyvo - Manage Trips</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/manageTrips.css">
    <!-- Add Font Awesome for icons -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.3/css/all.min.css">
</head>
<body>
    <!-- Include admin header -->
    <jsp:include page="/WEB-INF/views/headers/adminHeader.jsp" />
    
    <div class="container">
        <!-- Page header with title and add trip button -->
        <div class="page-header">
            <h1 class="page-title">Manage Bus Trips</h1>
            <a href="${pageContext.request.contextPath}/admin/trips?action=showAddForm" class="btn btn-primary">
                <i class="fas fa-plus"></i> Add New Trip
            </a>
        </div>
        
        <!-- Display success or error messages -->
        <c:if test="${not empty sessionScope.message}">
            <div class="alert alert-success">
                ${sessionScope.message}
                <c:remove var="message" scope="session" />
            </div>
        </c:if>
        <c:if test="${not empty sessionScope.error}">
            <div class="alert alert-danger">
                ${sessionScope.error}
                <c:remove var="error" scope="session" />
            </div>
        </c:if>
        
        <!-- Trip statistics -->
        <div class="stats-grid">
            <div class="stats-card">
                <div class="stats-card-title">Total Trips</div>
                <div class="stats-card-value">${trips.size()}</div>
            </div>
            <div class="stats-card">
                <div class="stats-card-title">Active Trips</div>
                <div class="stats-card-value">
                    <c:set var="activeCount" value="0" />
                    <c:forEach var="trip" items="${trips}">
                        <c:if test="${trip.departureTime.time > System.currentTimeMillis()}">
                            <c:set var="activeCount" value="${activeCount + 1}" />
                        </c:if>
                    </c:forEach>
                    ${activeCount}
                </div>
            </div>
            <div class="stats-card">
                <div class="stats-card-title">Today's Trips</div>
                <div class="stats-card-value">
                    <c:set var="todayCount" value="0" />
                    <jsp:useBean id="today" class="java.util.Date" />
                    <c:forEach var="trip" items="${trips}">
                        <jsp:useBean id="tripDate" class="java.util.Date" />
                        <c:set target="${tripDate}" property="time" value="${trip.departureTime.time}" />
                        <fmt:formatDate var="tripDateStr" value="${tripDate}" pattern="yyyy-MM-dd" />
                        <fmt:formatDate var="todayStr" value="${today}" pattern="yyyy-MM-dd" />
                        <c:if test="${tripDateStr eq todayStr}">
                            <c:set var="todayCount" value="${todayCount + 1}" />
                        </c:if>
                    </c:forEach>
                    ${todayCount}
                </div>
            </div>
            <div class="stats-card">
                <div class="stats-card-title">Total Seats</div>
                <div class="stats-card-value">
                    <c:set var="totalSeats" value="0" />
                    <c:forEach var="trip" items="${trips}">
                        <c:set var="totalSeats" value="${totalSeats + trip.totalSeats}" />
                    </c:forEach>
                    ${totalSeats}
                </div>
            </div>
        </div>
        
        <!-- Add Trip Form (shown conditionally) -->
        <div class="form-container ${showAddForm ? '' : 'hidden'}">
            <h2 class="form-title">Add New Trip</h2>
            <form action="${pageContext.request.contextPath}/admin/trips" method="post">
                <input type="hidden" name="action" value="add">
                
                <div class="form-row">
                    <div class="form-group">
                        <label class="form-label" for="origin">Origin:</label>
                        <input type="text" id="origin" name="origin" required class="form-control" placeholder="e.g. Cairo">
                    </div>
                    
                    <div class="form-group">
                        <label class="form-label" for="destination">Destination:</label>
                        <input type="text" id="destination" name="destination" required class="form-control" placeholder="e.g. Alexandria">
                    </div>
                    
                    <div class="form-group">
                        <label class="form-label" for="travelType">Travel Type:</label>
                        <select id="travelType" name="travelType" required class="form-control">
                            <option value="City">City</option>
                            <option value="Inter-City">Inter-City</option>
                        </select>
                    </div>
                </div>
                
                <div class="form-row">
                    <div class="form-group">
                        <label class="form-label" for="departureTime">Departure Time:</label>
                        <input type="datetime-local" id="departureTime" name="departureTime" required class="form-control">
                    </div>
                    
                    <div class="form-group">
                        <label class="form-label" for="arrivalTime">Arrival Time:</label>
                        <input type="datetime-local" id="arrivalTime" name="arrivalTime" required class="form-control">
                    </div>
                    
                    <div class="form-group">
                        <label class="form-label" for="totalSeats">Total Seats:</label>
                        <input type="number" id="totalSeats" name="totalSeats" required class="form-control" min="1" max="100" value="40">
                    </div>
                </div>
                
                <div class="form-actions">
                    <a href="${pageContext.request.contextPath}/admin/trips" class="btn btn-danger">Cancel</a>
                    <button type="submit" class="btn btn-success">Add Trip</button>
                </div>
            </form>
        </div>
        
        <!-- Trips Table -->
        <div class="table-responsive">
            <table class="trips-table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Origin</th>
                        <th>Destination</th>
                        <th>Travel Type</th>
                        <th>Departure Time</th>
                        <th>Arrival Time</th>
                        <th>Total Seats</th>
                        <th>Available Seats</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty trips}">
                            <tr>
                                <td colspan="9" style="text-align:center;">No trips found</td>
                            </tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="trip" items="${trips}">
                                <tr>
                                    <td>${trip.tripId}</td>
                                    <td>${trip.origin}</td>
                                    <td>${trip.destination}</td>
                                    <td>${trip.travelType.value}</td>
                                    <td><fmt:formatDate value="${trip.departureTime}" pattern="yyyy-MM-dd HH:mm" /></td>
                                    <td><fmt:formatDate value="${trip.arrivalTime}" pattern="yyyy-MM-dd HH:mm" /></td>
                                    <td>${trip.totalSeats}</td>
                                    <td>${trip.totalSeats - trip.bookedSeats - trip.reservedSeats}</td>
                                    <td class="actions">
                                        <a href="${pageContext.request.contextPath}/admin/trips?action=showEditForm&tripId=${trip.tripId}" class="btn btn-info">
                                            <i class="fas fa-edit"></i> Edit
                                        </a>
                                        <a href="${pageContext.request.contextPath}/admin/trips?action=showDeleteConfirm&tripId=${trip.tripId}" class="btn btn-danger">
                                            <i class="fas fa-trash"></i> Delete
                                        </a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>
    
    <!-- Edit Trip Form (shown conditionally) -->
    <c:if test="${showEditForm}">
        <div class="form-container">
            <h2 class="form-title">Edit Trip</h2>
            <form action="${pageContext.request.contextPath}/admin/trips" method="post">
                <input type="hidden" name="action" value="edit">
                <input type="hidden" name="tripId" value="${tripToEdit.tripId}">
                
                <div class="form-row">
                    <div class="form-group">
                        <label class="form-label" for="origin">Origin:</label>
                        <input type="text" id="origin" name="origin" required class="form-control" 
                               value="${tripToEdit.origin}">
                    </div>
                    
                    <div class="form-group">
                        <label class="form-label" for="destination">Destination:</label>
                        <input type="text" id="destination" name="destination" required class="form-control" 
                               value="${tripToEdit.destination}">
                    </div>
                    
                    <div class="form-group">
                        <label class="form-label" for="travelType">Travel Type:</label>
                        <select id="travelType" name="travelType" required class="form-control">
                            <option value="City" ${tripToEdit.travelType.value == 'City' ? 'selected' : ''}>City</option>
                            <option value="Inter-City" ${tripToEdit.travelType.value == 'Inter-City' ? 'selected' : ''}>Inter-City</option>
                        </select>
                    </div>
                </div>
                
                <div class="form-row">
                    <div class="form-group">
                        <label class="form-label" for="departureTime">Departure Time:</label>
                        <input type="datetime-local" id="departureTime" name="departureTime" required class="form-control"
                               value="<fmt:formatDate value="${tripToEdit.departureTime}" pattern="yyyy-MM-dd'T'HH:mm" />">
                    </div>
                    
                    <div class="form-group">
                        <label class="form-label" for="arrivalTime">Arrival Time:</label>
                        <input type="datetime-local" id="arrivalTime" name="arrivalTime" required class="form-control"
                               value="<fmt:formatDate value="${tripToEdit.arrivalTime}" pattern="yyyy-MM-dd'T'HH:mm" />">
                    </div>
                    
                    <div class="form-group">
                        <label class="form-label" for="totalSeats">Total Seats:</label>
                        <input type="number" id="totalSeats" name="totalSeats" required class="form-control" 
                               min="1" max="100" value="${tripToEdit.totalSeats}">
                    </div>
                </div>
                
                <div class="form-actions">
                    <a href="${pageContext.request.contextPath}/admin/trips" class="btn btn-danger">Cancel</a>
                    <button type="submit" class="btn btn-success">Save Changes</button>
                </div>
            </form>
        </div>
    </c:if>
    
    <!-- Delete Confirmation Form (shown conditionally) -->
    <c:if test="${showDeleteConfirm}">
        <div class="form-container">
            <h2 class="form-title">Confirm Delete</h2>
            <div class="alert alert-warning">
                <p>Are you sure you want to delete this trip?</p>
                <p><strong>Trip ID:</strong> ${tripToDelete.tripId}</p>
                <p><strong>Origin:</strong> ${tripToDelete.origin}</p>
                <p><strong>Destination:</strong> ${tripToDelete.destination}</p>
                <p><strong>Departure:</strong> <fmt:formatDate value="${tripToDelete.departureTime}" pattern="yyyy-MM-dd HH:mm" /></p>
                <p class="text-danger"><strong>Warning:</strong> This action cannot be undone. If this trip has associated bookings, the delete operation will fail.</p>
            </div>
            <form action="${pageContext.request.contextPath}/admin/trips" method="post">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" name="tripId" value="${tripToDelete.tripId}">
                
                <div class="form-actions">
                    <a href="${pageContext.request.contextPath}/admin/trips" class="btn btn-primary">Cancel</a>
                    <button type="submit" class="btn btn-danger">Delete Trip</button>
                </div>
            </form>
        </div>
    </c:if>

    <!-- Server-side handling, no JavaScript needed -->
</body>
</html>