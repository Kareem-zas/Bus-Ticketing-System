<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/header.css">
<nav>
    <div class="logo">
        <img src="${pageContext.request.contextPath}/assets/images/Lyvo.png" alt="Lyvo Logo">
    </div>
    <ul>
        <li><a href="${pageContext.request.contextPath}/admin/home" class="${pageContext.request.servletPath == '/admin/home' ? 'active' : ''}">Home</a></li>
        <li><a href="${pageContext.request.contextPath}/admin/trips" class="${pageContext.request.servletPath == '/admin/trips' ? 'active' : ''}">Manage Trips</a></li>
        <li><a href="${pageContext.request.contextPath}/admin/fare-rules" class="${pageContext.request.servletPath == '/admin/fare-rules' ? 'active' : ''}">Configure Fare Rules</a></li>
        <li><a href="${pageContext.request.contextPath}/admin/reports" class="${pageContext.request.servletPath == '/admin/reports' ? 'active' : ''}">View Reports</a></li>
    </ul>
    <div class="logout-container">
        <a href="${pageContext.request.contextPath}/auth/logout" class="logout-btn">Logout</a>
    </div>
</nav>
