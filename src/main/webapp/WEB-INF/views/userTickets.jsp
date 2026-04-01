<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>Lyvo - My Tickets</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/4.7.0/css/font-awesome.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/userTickets.css">
</head>
<body>
    <!-- Include header -->
    <jsp:include page="/WEB-INF/views/headers/passengersHeader.jsp" />
    
    <div class="container">
        <h1>My Tickets</h1>
        
        <!-- Ticket Summary Statistics -->
        <div class="summary-section">
            <h3 class="summary-title">Ticket Summary</h3>
            
            <div class="summary-grid">
                <div class="summary-item">
                    <div class="summary-label">Total Tickets</div>
                    <div class="summary-value">${totalTickets}</div>
                </div>
                
                <c:set var="totalSpent" value="0" />
                <c:forEach var="ticket" items="${tickets}">
                    <c:set var="totalSpent" value="${totalSpent + ticket.price}" />
                </c:forEach>
                
                <div class="summary-item">
                    <div class="summary-label">Total Spent</div>
                    <div class="summary-value">$<fmt:formatNumber value="${totalSpent}" pattern="#,##0.00"/></div>
                </div>
                
                <c:if test="${not empty tickets}">
                    <div class="summary-item">
                        <div class="summary-label">Last Purchase</div>
                        <div class="summary-value">
                            <fmt:formatDate value="${tickets[0].purchaseTime}" pattern="dd MMM yyyy" />
                        </div>
                    </div>
                </c:if>
            </div>
        </div>
        
        <!-- Tickets List -->
        <div class="tickets-panel">
            <div class="tickets-header">
                <h2>Ticket History</h2>
                <span class="tickets-count">${totalTickets} Tickets</span>
            </div>
            
            <div class="tickets-body">
                <c:choose>
                    <c:when test="${empty tickets}">
                        <div class="no-tickets">
                            <i class="fa fa-ticket"></i>
                            <p>You haven't purchased any tickets yet.</p>
                            <a href="${pageContext.request.contextPath}/trips/search" class="btn-view">
                                <i class="fa fa-search"></i> Search Trips
                            </a>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <table class="tickets-table">
                            <thead>
                                <tr>
                                    <th>Ticket #</th>
                                    <th>Trip</th>
                                    <th>Travel Type</th>
                                    <th>Ticket Type</th>
                                    <th>Purchase Date</th>
                                    <th>Price</th>
                                    <th>Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="ticket" items="${tickets}">
                                    <tr>
                                        <td class="ticket-id">#${ticket.ticketId}</td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty ticket.trip}">
                                                    ${ticket.trip.origin} → ${ticket.trip.destination}
                                                </c:when>
                                                <c:otherwise>
                                                    Trip details not available
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>${ticket.travelType}</td>
                                        <td>
                                            <span class="ticket-type-tag ${ticket.ticketType.replace('_', '-').toLowerCase()}">
                                                ${ticket.ticketType.replace('_', ' ')}
                                            </span>
                                        </td>
                                        <td class="ticket-date">
                                            <fmt:formatDate value="${ticket.purchaseTime}" pattern="yyyy-MM-dd HH:mm" />
                                        </td>
                                        <td class="ticket-price">$<fmt:formatNumber value="${ticket.price}" pattern="#,##0.00"/></td>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/user/tickets/view?id=${ticket.ticketId}" class="btn-view">
                                                <i class="fa fa-eye"></i> View
                                            </a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                        
                        <!-- Pagination -->
                        <c:if test="${totalPages > 1}">
                            <ul class="pagination">
                                <li class="${currentPage == 1 ? 'disabled' : ''}">
                                    <a href="${currentPage == 1 ? '#' : pageContext.request.contextPath.concat('/user/tickets?page=').concat(currentPage - 1)}">
                                        <i class="fa fa-angle-left"></i> Previous
                                    </a>
                                </li>
                                
                                <c:forEach begin="1" end="${totalPages}" var="i">
                                    <c:choose>
                                        <c:when test="${currentPage == i}">
                                            <li class="active"><a href="#">${i}</a></li>
                                        </c:when>
                                        <c:otherwise>
                                            <li><a href="${pageContext.request.contextPath}/user/tickets?page=${i}">${i}</a></li>
                                        </c:otherwise>
                                    </c:choose>
                                </c:forEach>
                                
                                <li class="${currentPage == totalPages ? 'disabled' : ''}">
                                    <a href="${currentPage == totalPages ? '#' : pageContext.request.contextPath.concat('/user/tickets?page=').concat(currentPage + 1)}">
                                        Next <i class="fa fa-angle-right"></i>
                                    </a>
                                </li>
                            </ul>
                        </c:if>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
    
    <!-- Include footer -->
    <jsp:include page="/WEB-INF/views/headers/footer.jsp" />
</body>
</html>
