<%-- Shows all confirmed attendance and administrator cancellation actions. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/page-start.jspf" %>
<h1>Attendance</h1><c:if test="${param.cancelled eq '1'}"><p class="notice">Reservation cancelled.</p></c:if>
<c:choose><c:when test="${empty attendance}"><p>No confirmed reservations.</p></c:when><c:otherwise><table><thead><tr><th>Event</th><th>Student</th><th>Ticket</th><th>Checked in</th><th>Action</th></tr></thead><tbody>
<c:forEach var="row" items="${attendance}"><tr><td><c:out value="${row.eventTitle}" /></td><td><c:out value="${row.username}" /></td><td><code><c:out value="${row.ticketCode}" /></code></td><td><c:out value="${row.checkedIn}" /></td><td><form method="post" action="${pageContext.request.contextPath}/admin/action"><input type="hidden" name="csrfToken" value="${csrfToken}"><input type="hidden" name="action" value="cancel"><input type="hidden" name="ticketCode" value="${row.ticketCode}"><button type="submit">Cancel reservation</button></form></td></tr></c:forEach>
</tbody></table></c:otherwise></c:choose>
<%@ include file="/WEB-INF/views/fragments/page-end.jspf" %>
