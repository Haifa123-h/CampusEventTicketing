<%-- Shows the organiser home and owned event actions. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/page-start.jspf" %>
<h1>Organiser home</h1>
<p>Manage your events and see confirmed attendees.</p>
<p><a class="button-link" href="${pageContext.request.contextPath}/organiser/events">My events</a></p>
<%@ include file="/WEB-INF/views/fragments/page-end.jspf" %>
