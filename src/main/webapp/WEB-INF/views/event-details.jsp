<%-- Displays the public details and remaining seats for one event. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title><c:out value="${event.title}" /></title>
</head>
<body>
    <main>
        <p><a href="${pageContext.request.contextPath}/events">All events</a></p>
        <h1><c:out value="${event.title}" /></h1>
        <p><c:out value="${event.description}" /></p>
        <dl>
            <dt>When</dt><dd><c:out value="${event.startsAt}" /></dd>
            <dt>Where</dt><dd><c:out value="${event.venueName}" /></dd>
            <dt>Category</dt><dd><c:out value="${event.categoryName}" /></dd>
            <dt>Capacity</dt><dd><c:out value="${event.capacity}" /></dd>
            <dt>Seats left</dt><dd><c:out value="${event.seatsLeft}" /></dd>
        </dl>
    </main>
</body>
</html>
