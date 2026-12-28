<%-- Lists the authenticated organiser's events. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/page-start.jspf" %>
<h1>My events</h1>
<p><a class="button-link" href="${pageContext.request.contextPath}/organiser/events/new">Create event</a></p>
<c:choose><c:when test="${empty events}"><p>You have no events yet.</p></c:when><c:otherwise>
<table><thead><tr><th>Event</th><th>Starts</th><th>Seats left</th><th>Actions</th></tr></thead><tbody>
<c:forEach var="event" items="${events}"><tr><td><c:out value="${event.title}" /></td><td><c:out value="${event.startsAt}" /></td><td><c:out value="${event.seatsLeft}" /></td><td><a href="${pageContext.request.contextPath}/organiser/events/${event.id}/edit">Edit</a> · <a href="${pageContext.request.contextPath}/organiser/events/${event.id}/attendance">Reservations and attendance</a></td></tr></c:forEach>
</tbody></table></c:otherwise></c:choose>
<%@ include file="/WEB-INF/views/fragments/page-end.jspf" %>
