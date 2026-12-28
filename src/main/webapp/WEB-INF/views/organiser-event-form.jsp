<%-- Creates or edits an organiser-owned event. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ include file="/WEB-INF/views/fragments/page-start.jspf" %>
<h1><c:choose><c:when test="${empty event}">Create event</c:when><c:otherwise>Edit event</c:otherwise></c:choose></h1>
<c:if test="${not empty eventError}"><p class="error" role="alert"><c:out value="${eventError}" /></p></c:if>
<form method="post" action="${pageContext.request.contextPath}/organiser/events/save" class="stack-form">
<input type="hidden" name="csrfToken" value="${csrfToken}"><c:if test="${not empty event}"><input type="hidden" name="id" value="${event.id}"></c:if>
<label>Title <input name="title" maxlength="160" required value="${fn:escapeXml(event.title)}"></label>
<label>Description <textarea name="description" maxlength="4000" required><c:out value="${event.description}" /></textarea></label>
<label>Starts at <input type="datetime-local" name="startsAt" required value="${fn:escapeXml(event.startsAt)}"></label>
<label>Capacity <input type="number" name="capacity" min="1" required value="<c:out value='${event.capacity}' />"></label>
<label>Venue <select name="venueId" required><c:forEach var="venue" items="${venues}"><option value="${venue.id}" <c:if test="${event.venueId eq venue.id}">selected</c:if>><c:out value="${venue.name}" /> — <c:out value="${venue.location}" /></option></c:forEach></select></label>
<label>Category <select name="categoryId" required><c:forEach var="category" items="${categories}"><option value="${category.id}" <c:if test="${event.categoryId eq category.id}">selected</c:if>><c:out value="${category.name}" /></option></c:forEach></select></label>
<button type="submit">Save event</button>
</form>
<%@ include file="/WEB-INF/views/fragments/page-end.jspf" %>
