<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Lyvo - Manage Fare Rules</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/manageFareRules.css">
    <!-- Add Font Awesome for icons -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.3/css/all.min.css">
</head>
<body>
    <!-- Include admin header -->
    <jsp:include page="/WEB-INF/views/headers/adminHeader.jsp" />
    
    <div class="container">
        <!-- Page header with title and add fare rule button -->
        <div class="page-header">
            <h1 class="page-title">Manage Fare Rules</h1>
            <a href="${pageContext.request.contextPath}/admin/fare-rules?action=add" class="btn btn-primary">
                <i class="fas fa-plus"></i> Add New Fare Rule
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
        <c:if test="${not empty requestScope.error}">
            <div class="alert alert-danger">
                ${requestScope.error}
            </div>
        </c:if>
        
        <!-- Stats cards -->
        <div class="stats-grid">
            <div class="stats-card">
                <div class="stats-card-title">Total Rules</div>
                <div class="stats-card-value">${fareRules.size()}</div>
            </div>
            <div class="stats-card">
                <div class="stats-card-title">City Rules</div>
                <div class="stats-card-value">
                    <c:set var="cityCount" value="0" />
                    <c:forEach var="rule" items="${fareRules}">
                        <c:if test="${rule.travelType.value == 'city'}">
                            <c:set var="cityCount" value="${cityCount + 1}" />
                        </c:if>
                    </c:forEach>
                    ${cityCount}
                </div>
            </div>
            <div class="stats-card">
                <div class="stats-card-title">Inter-City Rules</div>
                <div class="stats-card-value">
                    <c:set var="interCityCount" value="0" />
                    <c:forEach var="rule" items="${fareRules}">
                        <c:if test="${rule.travelType.value == 'inter_city'}">
                            <c:set var="interCityCount" value="${interCityCount + 1}" />
                        </c:if>
                    </c:forEach>
                    ${interCityCount}
                </div>
            </div>
            <div class="stats-card">
                <div class="stats-card-title">Categories</div>
                <div class="stats-card-value">
                    <c:set var="uniqueCategories" value="0" />
                    <c:set var="categories" value="" />
                    <c:forEach var="rule" items="${fareRules}">
                        <c:if test="${!categories.contains(rule.userCategory.value)}">
                            <c:set var="uniqueCategories" value="${uniqueCategories + 1}" />
                            <c:set var="categories" value="${categories}${rule.userCategory.value}," />
                        </c:if>
                    </c:forEach>
                    ${uniqueCategories}
                </div>
            </div>
        </div>
        
        <!-- Add Fare Rule Form (shown conditionally) -->
        <c:if test="${addMode}">
            <div class="form-container">
                <h2 class="form-title">Add New Fare Rule</h2>
                <form action="${pageContext.request.contextPath}/admin/fare-rules" method="post">
                    <input type="hidden" name="action" value="add">
                    
                    <div class="form-row">
                        <div class="form-group">
                            <label class="form-label" for="travelType">Travel Type:</label>
                            <select id="travelType" name="travelType" required class="form-control">
                                <c:forEach var="type" items="${travelTypes}">
                                    <option value="${type.value}">${type.value.replace('_', '-').toUpperCase()}</option>
                                </c:forEach>
                            </select>
                        </div>
                        
                        <div class="form-group">
                            <label class="form-label" for="ticketType">Ticket Type:</label>
                            <select id="ticketType" name="ticketType" required class="form-control">
                                <c:forEach var="type" items="${ticketTypes}">
                                    <option value="${type.value}">${type.value.replace('_', ' ').toUpperCase()}</option>
                                </c:forEach>
                            </select>
                        </div>
                        
                        <div class="form-group">
                            <label class="form-label" for="userCategory">User Category:</label>
                            <select id="userCategory" name="userCategory" required class="form-control">
                                <c:forEach var="category" items="${userCategories}">
                                    <option value="${category.value}">${category.value.toUpperCase()}</option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>
                    
                    <div class="form-row">
                        <div class="form-group">
                            <label class="form-label" for="baseFare">Base Fare ($):</label>
                            <input type="number" id="baseFare" name="baseFare" required class="form-control" 
                                   min="0" step="0.01" placeholder="0.00">
                        </div>
                        
                        <div class="form-group">
                            <label class="form-label" for="userDiscount">User Discount (%):</label>
                            <input type="number" id="userDiscount" name="userDiscount" required class="form-control" 
                                   min="0" max="100" value="0">
                        </div>
                        
                        <div class="form-group">
                            <label class="form-label" for="eveningDiscount">Evening Discount (%):</label>
                            <input type="number" id="eveningDiscount" name="eveningDiscount" required class="form-control" 
                                   min="0" max="100" value="0">
                        </div>
                    </div>
                    
                    <div class="form-actions">
                        <a href="${pageContext.request.contextPath}/admin/fare-rules" class="btn btn-danger">Cancel</a>
                        <button type="submit" class="btn btn-success">Add Fare Rule</button>
                    </div>
                </form>
            </div>
        </c:if>
        
        <!-- Edit Fare Rule Form (shown conditionally) -->
        <c:if test="${editMode}">
            <div class="form-container">
                <h2 class="form-title">Edit Fare Rule</h2>
                <form action="${pageContext.request.contextPath}/admin/fare-rules" method="post">
                    <input type="hidden" name="action" value="update">
                    <input type="hidden" name="id" value="${fareRule.id}">
                    
                    <div class="form-row">
                        <div class="form-group">
                            <label class="form-label" for="travelType">Travel Type:</label>
                            <select id="travelType" name="travelType" required class="form-control">
                                <c:forEach var="type" items="${travelTypes}">
                                    <option value="${type.value}" ${fareRule.travelType.value == type.value ? 'selected' : ''}>
                                        ${type.value.replace('_', '-').toUpperCase()}
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        
                        <div class="form-group">
                            <label class="form-label" for="ticketType">Ticket Type:</label>
                            <select id="ticketType" name="ticketType" required class="form-control">
                                <c:forEach var="type" items="${ticketTypes}">
                                    <option value="${type.value}" ${fareRule.ticketType.value == type.value ? 'selected' : ''}>
                                        ${type.value.replace('_', ' ').toUpperCase()}
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        
                        <div class="form-group">
                            <label class="form-label" for="userCategory">User Category:</label>
                            <select id="userCategory" name="userCategory" required class="form-control">
                                <c:forEach var="category" items="${userCategories}">
                                    <option value="${category.value}" ${fareRule.userCategory.value == category.value ? 'selected' : ''}>
                                        ${category.value.toUpperCase()}
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>
                    
                    <div class="form-row">
                        <div class="form-group">
                            <label class="form-label" for="baseFare">Base Fare ($):</label>
                            <input type="number" id="baseFare" name="baseFare" required class="form-control" 
                                   min="0" step="0.01" value="${fareRule.baseFare}">
                        </div>
                        
                        <div class="form-group">
                            <label class="form-label" for="userDiscount">User Discount (%):</label>
                            <input type="number" id="userDiscount" name="userDiscount" required class="form-control" 
                                   min="0" max="100" value="${fareRule.userDiscountPercent}">
                        </div>
                        
                        <div class="form-group">
                            <label class="form-label" for="eveningDiscount">Evening Discount (%):</label>
                            <input type="number" id="eveningDiscount" name="eveningDiscount" required class="form-control" 
                                   min="0" max="100" value="${fareRule.eveningDiscountPercent}">
                        </div>
                    </div>
                    
                    <div class="form-actions">
                        <a href="${pageContext.request.contextPath}/admin/fare-rules" class="btn btn-danger">Cancel</a>
                        <button type="submit" class="btn btn-success">Save Changes</button>
                    </div>
                </form>
            </div>
        </c:if>
        
        <!-- Fare Rules Table -->
        <c:if test="${not addMode and not editMode}">
            <div class="table-responsive">
                <table class="rules-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Travel Type</th>
                            <th>Ticket Type</th>
                            <th>User Category</th>
                            <th>Base Fare</th>
                            <th>User Discount</th>
                            <th>Evening Discount</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty fareRules}">
                                <tr>
                                    <td colspan="8" style="text-align:center;">No fare rules found</td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="rule" items="${fareRules}">
                                    <tr>
                                        <td>${rule.id}</td>
                                        <td>${rule.travelType.value.replace('_', '-').toUpperCase()}</td>
                                        <td>${rule.ticketType.value.replace('_', ' ').toUpperCase()}</td>
                                        <td>${rule.userCategory.value.toUpperCase()}</td>
                                        <td>$${rule.baseFare}</td>
                                        <td>${rule.userDiscountPercent}%</td>
                                        <td>${rule.eveningDiscountPercent}%</td>
                                        <td class="actions">
                                            <a href="${pageContext.request.contextPath}/admin/fare-rules?action=edit&id=${rule.id}" class="btn btn-info">
                                                <i class="fas fa-edit"></i> Edit
                                            </a>
                                            <a href="${pageContext.request.contextPath}/admin/fare-rules?action=delete&id=${rule.id}" 
                                               class="btn btn-danger" onclick="return confirm('Are you sure you want to delete this fare rule?');">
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
        </c:if>
    </div>
</body>
</html>
