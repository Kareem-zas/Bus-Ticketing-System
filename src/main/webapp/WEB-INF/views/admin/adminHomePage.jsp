<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Lyvo - Admin Dashboard</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/adminHomePage.css">
</head>
<body>
    <!-- Include admin header -->
    <jsp:include page="/WEB-INF/views/headers/adminHeader.jsp" />
    
    <!-- Welcome Section -->
    <section class="welcome-section">
        <h1>Admin Dashboard</h1>
        <p>Welcome to the Lyvo Bus Ticketing System administration panel. From here, you can manage trips, configure fare rules, and view reports.</p>
    </section>
    
</body>
</html>