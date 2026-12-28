<%-- Lists the student's reservations and current ticket codes. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ include file="/WEB-INF/views/fragments/page-start.jspf" %>
<h1>My reservations</h1>
<c:if test="${not empty reservationMessage}"><p class="notice" role="status"><c:out value="${reservationMessage}" /></p></c:if>
<c:if test="${not empty reservationError}"><p class="error" role="alert"><c:out value="${reservationError}" /></p></c:if>
<c:choose>
    <c:when test="${empty reservations}"><p>You have no reservations yet.</p></c:when>
    <c:otherwise>
        <table>
            <thead><tr><th>Event</th><th>When</th><th>Status</th><th>Ticket code</th><th>Action</th></tr></thead>
            <tbody>
                <c:forEach var="reservation" items="${reservations}">
                    <tr>
                        <td><a href="${pageContext.request.contextPath}/events/${reservation.eventId}"><c:out value="${reservation.eventTitle}" /></a></td>
                        <td><c:out value="${reservation.eventStartsAt}" /></td>
                        <td><c:out value="${reservation.status}" /></td>
                        <td><c:if test="${not empty reservation.ticketCode}"><code><c:out value="${reservation.ticketCode}" /></code></c:if></td>
                        <td>
                            <c:if test="${reservation.status eq 'CONFIRMED'}">
                                <form method="post" action="${pageContext.request.contextPath}/student/reservations">
                                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                                    <input type="hidden" name="ticketCode" value="${fn:escapeXml(reservation.ticketCode)}">
                                    <button type="submit">Cancel</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/fragments/page-end.jspf" %>
