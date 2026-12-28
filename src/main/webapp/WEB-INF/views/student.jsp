<%-- Shows the student home and links to browsing and own reservations. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/page-start.jspf" %>
<h1>Student home</h1>
<p>Find a campus event, reserve a seat, and keep your ticket code here.</p>
<section aria-label="Student actions">
    <p><a class="button-link" href="${pageContext.request.contextPath}/events">Browse upcoming events</a></p>
    <p><a class="button-link" href="${pageContext.request.contextPath}/student/reservations">My reservations and tickets</a></p>
</section>
<%@ include file="/WEB-INF/views/fragments/page-end.jspf" %>
