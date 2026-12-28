<%-- Shows confirmed attendee ticket and check-in information. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/page-start.jspf" %>
<h1>Reservations and attendance</h1>
<c:choose><c:when test="${empty attendees}"><p>No confirmed reservations.</p></c:when><c:otherwise>
<table><thead><tr><th>Student</th><th>Ticket</th><th>Checked in</th></tr></thead><tbody>
<c:forEach var="attendee" items="${attendees}"><tr><td><c:out value="${attendee.username}" /></td><td><code><c:out value="${attendee.ticketCode}" /></code></td><td><c:out value="${attendee.checkedIn}" /></td></tr></c:forEach>
</tbody></table></c:otherwise></c:choose>
<%@ include file="/WEB-INF/views/fragments/page-end.jspf" %>
