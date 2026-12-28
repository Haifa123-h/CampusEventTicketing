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
        <c:if test="${not empty reservationError}"><p role="alert"><c:out value="${reservationError}" /></p></c:if>
        <h1><c:out value="${event.title}" /></h1>
        <p><c:out value="${event.description}" /></p>
        <dl>
            <dt>When</dt><dd><c:out value="${event.startsAt}" /></dd>
            <dt>Where</dt><dd><c:out value="${event.venueName}" /></dd>
            <dt>Category</dt><dd><c:out value="${event.categoryName}" /></dd>
            <dt>Capacity</dt><dd><c:out value="${event.capacity}" /></dd>
            <dt>Seats left</dt><dd><c:out value="${event.seatsLeft}" /></dd>
        </dl>
        <c:if test="${canReserve and event.seatsLeft gt 0}">
            <form method="post" action="${pageContext.request.contextPath}/events/${event.id}/reserve">
                <input type="hidden" name="csrfToken" value="${csrfToken}">
                <button type="submit">Reserve one seat</button>
            </form>
        </c:if>
        <c:if test="${canReserve and event.seatsLeft eq 0}"><p>This event is full.</p></c:if>
    </main>
</body>
</html>
