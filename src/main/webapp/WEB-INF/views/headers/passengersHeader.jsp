<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/header.css">
<nav>
    <div class="logo">
        <img src="${pageContext.request.contextPath}/assets/images/Lyvo.png" alt="Lyvo Logo">
    </div>
    <ul>
        <li><a href="${pageContext.request.contextPath}/home" class="${pageContext.request.servletPath == '/home' ? 'active' : ''}">Home</a></li>
        <li><a href="${pageContext.request.contextPath}/trips/search" class="${pageContext.request.servletPath == '/trips/search' ? 'active' : ''}">Search Trips</a></li>
        <li><a href="${pageContext.request.contextPath}/fares/estimate" class="${pageContext.request.servletPath == '/fares/estimate' ? 'active' : ''}">Estimate Fare</a></li>
        <li><a href="${pageContext.request.contextPath}/user/tickets" class="${pageContext.request.servletPath == '/user/tickets' ? 'active' : ''}">View Purchased Tickets</a></li>
    </ul>
    <div class="logout-container">
        <a href="${pageContext.request.contextPath}/auth/logout" class="logout-btn">Logout</a>
    </div>
</nav>