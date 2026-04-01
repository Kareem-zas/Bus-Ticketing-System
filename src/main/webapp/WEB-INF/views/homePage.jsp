<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title>Lyvo - Home</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/4.7.0/css/font-awesome.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/homePage.css">
</head>
<body>
    <!-- Include header -->
    <jsp:include page="/WEB-INF/views/headers/passengersHeader.jsp" />
    
    <!-- Welcome Section -->
    <section class="welcome-section">
        <h1>Welcome to Lyvo Bus Ticketing</h1>
        <p>Your one-stop solution for city and inter-city bus transportation. We provide convenient, affordable, and reliable bus ticketing services for all your travel needs.</p>
    </section>
    
    <!-- Why Choose Us Section -->
    <section class="why-choose-us">
        <h2>Why Choose Us</h2>
        <div class="reasons">
            <div class="reason">
                <i class="fa fa-ticket"></i>
                <h3>Easy Booking</h3>
                <p>Book with just a few clicks</p>
            </div>
            <div class="reason">
                <i class="fa fa-calendar"></i>
                <h3>Various Passes</h3>
                <p>Daily to monthly options</p>
            </div>
            <div class="reason">
                <i class="fa fa-percent"></i>
                <h3>Discounts</h3>
                <p>Special rates for everyone</p>
            </div>
            <div class="reason">
                <i class="fa fa-lock"></i>
                <h3>Secure</h3>
                <p>Safe payment processing</p>
            </div>
        </div>
    </section>
    
    <!-- Include footer -->
    <jsp:include page="/WEB-INF/views/headers/footer.jsp" />
</body>
</html>