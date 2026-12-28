<%-- Confirms a student's reservation and shows the issued ticket code. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/page-start.jspf" %>
<h1>Reservation confirmed</h1>
<p>Your seat for <strong><c:out value="${receipt.eventTitle}" /></strong> is reserved.</p>
<p>Reserved at <c:out value="${receipt.reservedAt}" /></p>
<p>Ticket code: <code><c:out value="${receipt.ticketCode}" /></code></p>
<p><a href="${pageContext.request.contextPath}/student/reservations">My reservations</a></p>
<%@ include file="/WEB-INF/views/fragments/page-end.jspf" %>
