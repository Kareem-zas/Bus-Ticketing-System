<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title>Lyvo - Sign Up</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/signup_login.css">
</head>
<body>
    <div class="signup-container">
        <h2>Create a Lyvo Account</h2>
        
        <% if(request.getAttribute("error") != null) { %>
            <div class="error-message">
                <%= request.getAttribute("error") %>
            </div>
        <% } %>
        
        <form action="${pageContext.request.contextPath}/auth/signup" method="post">
            <div class="form-group">
                <label for="username">Username:</label>
                <input type="text" id="username" name="username" required>
            </div>
            
            <div class="form-group">
                <label for="password">Password:</label>
                <input type="password" id="password" name="password" required>
            </div>
            
            <div class="form-group">
                <label for="confirmPassword">Confirm Password:</label>
                <input type="password" id="confirmPassword" name="confirmPassword" required>
            </div>
            
            <div class="form-group">
                <label for="fullName">Full Name:</label>
                <input type="text" id="fullName" name="fullName" required>
            </div>
            
            <div class="form-group">
                <label for="email">Email:</label>
                <input type="email" id="email" name="email" required>
            </div>
            
            <div class="form-group">
                <label for="userCategory">Category:</label>
                <select id="userCategory" name="userCategory">
                    <option value="regular">Regular</option>
                    <option value="student">Student</option>
                    <option value="senior">Senior</option>
                </select>
            </div>
            
            <div class="form-group">
                <button type="submit">Sign Up</button>
            </div>
        </form>
        
        <div class="links">
            <p>Already have an account? <a href="${pageContext.request.contextPath}/login.jsp">Login</a></p>
        </div>
    </div>
</body>
</html>
