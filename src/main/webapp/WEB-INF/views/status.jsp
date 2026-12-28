<%-- Displays the current database user count. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/page-start.jspf" %>
<h1>Application status</h1>
<p>Users in the database: <strong><c:out value="${userCount}" /></strong></p>
<%@ include file="/WEB-INF/views/fragments/page-end.jspf" %>
