<%-- Displays the public login form and one generic credential error. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/page-start.jspf" %>
<h1>Sign in</h1>
<c:if test="${not empty loginError}"><p class="error" role="alert"><c:out value="${loginError}" /></p></c:if>
<form class="stack" method="post" action="${pageContext.request.contextPath}/login">
    <input type="hidden" name="csrfToken" value="${csrfToken}">
    <label>Username <input name="username" autocomplete="username" required></label>
    <label>Password <input type="password" name="password" autocomplete="current-password" required></label>
    <button type="submit">Sign in</button>
</form>
<%@ include file="/WEB-INF/views/fragments/page-end.jspf" %>
