<%-- Displays upcoming public events with their remaining seat counts. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/page-start.jspf" %>
<h1>Upcoming events</h1>
<c:choose>
    <c:when test="${empty events}"><p>No upcoming events are listed.</p></c:when>
    <c:otherwise>
        <ul>
            <c:forEach var="event" items="${events}">
                <li>
                    <h2><a href="${pageContext.request.contextPath}/events/${event.id}"><c:out value="${event.title}" /></a></h2>
                    <p><c:out value="${event.startsAt}" /> · <c:out value="${event.venueName}" /> · <c:out value="${event.categoryName}" /></p>
                    <p><c:out value="${event.seatsLeft}" /> seats left</p>
                </li>
            </c:forEach>
        </ul>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/fragments/page-end.jspf" %>
