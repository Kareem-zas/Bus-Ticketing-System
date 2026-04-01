<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>Lyvo - Sales Reports</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/reports.css">
    <!-- Include Chart.js for data visualization -->
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
</head>
<body>
    <!-- Include admin header -->
    <jsp:include page="/WEB-INF/views/headers/adminHeader.jsp" />
    
    <!-- Reports Section -->
    <section class="reports-section">
        <h1>Ticket Sales Reports</h1>
        
        <!-- Error Message Display -->
        <c:if test="${not empty sessionScope.error}">
            <div class="error-message">
                ${sessionScope.error}
                <c:remove var="error" scope="session" />
            </div>
        </c:if>
        
        <!-- Filter Form -->
        <div class="filter-panel">
            <h2>Filter Reports</h2>
            <form action="${pageContext.request.contextPath}/admin/reports" method="GET">
                <div class="form-group">
                    <label for="reportType">Report Type:</label>
                    <select id="reportType" name="reportType" onchange="toggleFilterOptions()">
                        <option value="all">All Reports</option>
                        <option value="dateRange" ${param.reportType == 'dateRange' ? 'selected' : ''}>By Date Range</option>
                        <option value="ticketType" ${param.reportType == 'ticketType' ? 'selected' : ''}>By Ticket Type</option>
                        <option value="userCategory" ${param.reportType == 'userCategory' ? 'selected' : ''}>By User Category</option>
                    </select>
                </div>
                
                <div class="form-group date-range">
                    <label for="startDate">From:</label>
                    <input type="date" id="startDate" name="startDate" value="${startDate}">
                    
                    <label for="endDate">To:</label>
                    <input type="date" id="endDate" name="endDate" value="${endDate}">
                </div>
                
                <div id="ticketTypeFilter" class="form-group filter-option" style="display: none;">
                    <label for="ticketType">Ticket Type:</label>
                    <select id="ticketType" name="ticketType">
                        <option value="">Select Ticket Type</option>
                        <option value="ONE_TRIP" ${param.ticketType == 'ONE_TRIP' ? 'selected' : ''}>One-Trip</option>
                        <option value="DAILY_PASS" ${param.ticketType == 'DAILY_PASS' ? 'selected' : ''}>Daily Pass</option>
                        <option value="WEEKLY_PASS" ${param.ticketType == 'WEEKLY_PASS' ? 'selected' : ''}>Weekly Pass</option>
                        <option value="MONTHLY_PASS" ${param.ticketType == 'MONTHLY_PASS' ? 'selected' : ''}>Monthly Pass</option>
                    </select>
                </div>
                
                <div id="userCategoryFilter" class="form-group filter-option" style="display: none;">
                    <label for="userCategory">User Category:</label>
                    <select id="userCategory" name="userCategory">
                        <option value="">Select User Category</option>
                        <option value="REGULAR" ${param.userCategory == 'REGULAR' ? 'selected' : ''}>Regular</option>
                        <option value="STUDENT" ${param.userCategory == 'STUDENT' ? 'selected' : ''}>Student</option>
                        <option value="SENIOR" ${param.userCategory == 'SENIOR' ? 'selected' : ''}>Senior</option>
                        <option value="CHILD" ${param.userCategory == 'CHILD' ? 'selected' : ''}>Child</option>
                    </select>
                </div>
                
                <div class="form-group">
                    <button type="submit" class="btn-apply">Apply Filters</button>
                    <a href="${pageContext.request.contextPath}/admin/reports" class="btn-reset">Reset Filters</a>
                </div>
            </form>
        </div>
        
        <!-- Summary Metrics -->
        <div class="summary-metrics">
            <div class="metric-card">
                <h3>Total Sales</h3>
                <p class="metric-value">${purchases.size()}</p>
                <p class="metric-label">Tickets Sold</p>
            </div>
            <div class="metric-card">
                <h3>Total Revenue</h3>
                <p class="metric-value">$<fmt:formatNumber value="${totalRevenue}" pattern="#,##0.00"/></p>
                <p class="metric-label">in the selected period</p>
            </div>
        </div>
        
        <!-- Charts Section -->
        <div class="charts-container">
            <div class="chart-box">
                <h3>Tickets by Type</h3>
                <canvas id="ticketTypeChart"></canvas>
            </div>
            <div class="chart-box">
                <h3>Users by Category</h3>
                <canvas id="userCategoryChart"></canvas>
            </div>
        </div>
        
        <!-- Detailed Report Table -->
        <div class="report-table">
            <h2>${reportTitle}</h2>
            <table>
                <thead>
                    <tr>
                        <th>Purchase ID</th>
                        <th>User ID</th>
                        <th>Trip ID</th>
                        <th>Ticket Type</th>
                        <th>Base Fare</th>
                        <th>Total Fare</th>
                        <th>Purchase Date</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="purchase" items="${purchases}">
                        <tr>
                            <td>${purchase.purchaseId}</td>
                            <td>${purchase.userId}</td>
                            <td>${purchase.tripId}</td>
                            <td>${purchase.ticketType.displayValue}</td>
                            <td>$<fmt:formatNumber value="${purchase.baseFare}" pattern="#,##0.00"/></td>
                            <td>$<fmt:formatNumber value="${purchase.totalFare}" pattern="#,##0.00"/></td>
                            <td><fmt:formatDate value="${purchase.purchaseDate}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                        </tr>
                    </c:forEach>
                    
                    <!-- If no purchases found, display message -->
                    <c:if test="${empty purchases}">
                        <tr>
                            <td colspan="7" class="no-data">No ticket purchases found for the selected criteria.</td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </section>
    
    <script>
        // Function to toggle filter options based on selected report type
        function toggleFilterOptions() {
            const reportType = document.getElementById('reportType').value;
            
            // Hide all filter options first
            document.querySelectorAll('.filter-option').forEach(option => {
                option.style.display = 'none';
            });
            
            // Show the relevant filter option based on report type
            if (reportType === 'ticketType') {
                document.getElementById('ticketTypeFilter').style.display = 'block';
            } else if (reportType === 'userCategory') {
                document.getElementById('userCategoryFilter').style.display = 'block';
            }
        }
        
        // Call the function on page load to set initial state
        document.addEventListener('DOMContentLoaded', function() {
            toggleFilterOptions();
            
            // Set up Ticket Type Chart
            const ticketTypeChart = new Chart(
                document.getElementById('ticketTypeChart'),
                {
                    type: 'pie',
                    data: {
                        labels: [
                            <c:forEach var="entry" items="${ticketTypeCounts}" varStatus="status">
                                '${entry.key}' ${!status.last ? ',' : ''}
                            </c:forEach>
                        ],
                        datasets: [{
                            data: [
                                <c:forEach var="entry" items="${ticketTypeCounts}" varStatus="status">
                                    ${entry.value} ${!status.last ? ',' : ''}
                                </c:forEach>
                            ],
                            backgroundColor: [
                                'rgba(255, 99, 132, 0.7)',
                                'rgba(54, 162, 235, 0.7)',
                                'rgba(255, 206, 86, 0.7)',
                                'rgba(75, 192, 192, 0.7)'
                            ]
                        }]
                    },
                    options: {
                        responsive: true,
                        plugins: {
                            legend: {
                                position: 'top',
                            },
                            title: {
                                display: false
                            }
                        }
                    }
                }
            );
            
            // Set up User Category Chart
            const userCategoryChart = new Chart(
                document.getElementById('userCategoryChart'),
                {
                    type: 'pie',
                    data: {
                        labels: [
                            <c:forEach var="entry" items="${userCategoryCounts}" varStatus="status">
                                '${entry.key}' ${!status.last ? ',' : ''}
                            </c:forEach>
                        ],
                        datasets: [{
                            data: [
                                <c:forEach var="entry" items="${userCategoryCounts}" varStatus="status">
                                    ${entry.value} ${!status.last ? ',' : ''}
                                </c:forEach>
                            ],
                            backgroundColor: [
                                'rgba(153, 102, 255, 0.7)',
                                'rgba(255, 159, 64, 0.7)',
                                'rgba(201, 203, 207, 0.7)',
                                'rgba(54, 162, 235, 0.7)'
                            ]
                        }]
                    },
                    options: {
                        responsive: true,
                        plugins: {
                            legend: {
                                position: 'top',
                            },
                            title: {
                                display: false
                            }
                        }
                    }
                }
            );
        });
    </script>
</body>
</html>
