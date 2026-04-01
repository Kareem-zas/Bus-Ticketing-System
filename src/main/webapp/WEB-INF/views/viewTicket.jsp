<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>Lyvo - View Ticket</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/4.7.0/css/font-awesome.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/checkout.css">
    <style>
        .ticket-container {
            max-width: 800px;
            margin: 20px auto;
            padding: 20px;
        }
        
        .ticket-card {
            background-color: #fff;
            border-radius: 8px;
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
            overflow: hidden;
            position: relative;
        }
        
        .ticket-header {
            background-color: #007bff;
            color: white;
            padding: 20px;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
        
        .ticket-header h2 {
            margin: 0;
            font-size: 1.8em;
        }
        
        .ticket-id {
            font-size: 1.2em;
        }
        
        .ticket-status {
            position: absolute;
            top: 20px;
            right: 20px;
            background-color: #28a745;
            color: white;
            padding: 5px 10px;
            border-radius: 4px;
            font-weight: bold;
            text-transform: uppercase;
        }
        
        .ticket-body {
            padding: 20px;
            position: relative;
        }
        
        .ticket-trip {
            display: flex;
            align-items: center;
            margin-bottom: 30px;
        }
        
        .ticket-station {
            flex: 1;
            text-align: center;
        }
        
        .ticket-station-name {
            font-size: 1.5em;
            font-weight: bold;
            margin-bottom: 5px;
        }
        
        .ticket-station-time {
            font-size: 1.2em;
        }
        
        .ticket-station-date {
            color: #6c757d;
        }
        
        .ticket-arrow {
            font-size: 2em;
            color: #007bff;
            padding: 0 20px;
        }
        
        .ticket-info {
            display: grid;
            grid-template-columns: repeat(2, 1fr);
            gap: 20px;
            margin-bottom: 30px;
        }
        
        .info-item {
            border: 1px solid #e9ecef;
            border-radius: 6px;
            padding: 15px;
        }
        
        .info-label {
            font-size: 0.9em;
            color: #6c757d;
            margin-bottom: 5px;
        }
        
        .info-value {
            font-size: 1.2em;
            font-weight: bold;
        }
        
        .ticket-price {
            text-align: center;
            margin-top: 30px;
            padding-top: 20px;
            border-top: 1px dashed #dee2e6;
        }
        
        .price-label {
            font-size: 1.2em;
            color: #495057;
            margin-bottom: 10px;
        }
        
        .price-value {
            font-size: 2em;
            font-weight: bold;
            color: #007bff;
        }
        
        .ticket-footer {
            padding: 20px;
            background-color: #f8f9fa;
            text-align: center;
            border-top: 1px solid #dee2e6;
        }
        
        .ticket-actions {
            margin-top: 20px;
            text-align: center;
        }
        
        .qr-code {
            text-align: center;
            margin: 20px 0;
        }
        
        .qr-code img {
            width: 150px;
            height: 150px;
            border: 1px solid #dee2e6;
            padding: 10px;
        }
    </style>
</head>
<body>
    <!-- Include header -->
    <jsp:include page="/WEB-INF/views/headers/passengersHeader.jsp" />
    
    <div class="ticket-container">
        <h1>Ticket Details</h1>
        
        <!-- Error message display if any -->
        <c:if test="${not empty error}">
            <div class="error-message">
                ${error}
            </div>
        </c:if>
        
        <div class="ticket-card">
            <div class="ticket-header">
                <div>
                    <h2>Lyvo Bus Ticket</h2>
                    <div class="ticket-type-label">
                        ${ticket.ticketType.replace('_', ' ')}
                    </div>
                </div>
                <div class="ticket-id">
                    #${ticket.ticketId}
                </div>
            </div>
            
            <div class="ticket-status">Valid</div>
            
            <div class="ticket-body">
                <c:if test="${not empty ticket.trip}">
                    <!-- Trip Details -->
                    <div class="ticket-trip">
                        <div class="ticket-station">
                            <div class="ticket-station-name">${ticket.trip.origin}</div>
                            <div class="ticket-station-time">
                                <fmt:formatDate value="${ticket.trip.departureTime}" pattern="HH:mm" />
                            </div>
                            <div class="ticket-station-date">
                                <fmt:formatDate value="${ticket.trip.departureTime}" pattern="dd MMM yyyy" />
                            </div>
                        </div>
                        
                        <div class="ticket-arrow">
                            <i class="fa fa-long-arrow-right"></i>
                        </div>
                        
                        <div class="ticket-station">
                            <div class="ticket-station-name">${ticket.trip.destination}</div>
                            <div class="ticket-station-time">
                                <fmt:formatDate value="${ticket.trip.arrivalTime}" pattern="HH:mm" />
                            </div>
                            <div class="ticket-station-date">
                                <fmt:formatDate value="${ticket.trip.arrivalTime}" pattern="dd MMM yyyy" />
                            </div>
                        </div>
                    </div>
                </c:if>
                
                <!-- Ticket Information -->
                <div class="ticket-info">
                    <div class="info-item">
                        <div class="info-label">Ticket Type</div>
                        <div class="info-value">${ticket.ticketType.replace('_', ' ')}</div>
                    </div>
                    
                    <div class="info-item">
                        <div class="info-label">Travel Type</div>
                        <div class="info-value">${ticket.travelType}</div>
                    </div>
                    
                    <div class="info-item">
                        <div class="info-label">Purchase Date</div>
                        <div class="info-value">
                            <fmt:formatDate value="${ticket.purchaseTime}" pattern="dd MMM yyyy, HH:mm" />
                        </div>
                    </div>
                    
                    <c:if test="${not empty ticket.trip}">
                        <div class="info-item">
                            <div class="info-label">Duration</div>
                            <div class="info-value">
                                <c:set var="durationMillis" value="${ticket.trip.arrivalTime.time - ticket.trip.departureTime.time}" />
                                <c:set var="durationHours" value="${Math.floor(durationMillis / 3600000)}" />
                                <c:set var="durationMinutes" value="${Math.floor((durationMillis % 3600000) / 60000)}" />
                                ${durationHours}h ${durationMinutes}m
                            </div>
                        </div>
                    </c:if>
                </div>
                
                <!-- QR Code for digital ticket -->
                <div class="qr-code">
                    <img src="https://api.qrserver.com/v1/create-qr-code/?size=150x150&data=LYVO-TICKET-${ticket.ticketId}" 
                         alt="Ticket QR Code">
                    <div>Scan this code when boarding</div>
                </div>
                
                <!-- Price -->
                <div class="ticket-price">
                    <div class="price-label">Price Paid</div>
                    <div class="price-value">$<fmt:formatNumber value="${ticket.price}" pattern="#,##0.00"/></div>
                </div>
            </div>
            
            <div class="ticket-footer">
                Thank you for choosing Lyvo Bus! Safe travels!
            </div>
        </div>
        
        <!-- Actions -->
        <div class="ticket-actions">
            <a href="${pageContext.request.contextPath}/user/tickets" class="btn btn-secondary">
                <i class="fa fa-arrow-left"></i> Back to My Tickets
            </a>
            <a href="#" onclick="window.print(); return false;" class="btn">
                <i class="fa fa-print"></i> Print Ticket
            </a>
            <a href="${pageContext.request.contextPath}/trips/search" class="btn btn-primary">
                <i class="fa fa-search"></i> Book Another Trip
            </a>
        </div>
    </div>
    
    <!-- Include footer -->
    <jsp:include page="/WEB-INF/views/headers/footer.jsp" />
</body>
</html>
