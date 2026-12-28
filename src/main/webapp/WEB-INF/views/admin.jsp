<%-- Shows the administrator role placeholder and CSRF-protected logout form. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="en">
<head><meta charset="UTF-8"><title>Administrator area</title></head>
<body><main><h1>Administrator area</h1><p>Signed in as <c:out value="${currentUser.username}" /></p>
    <form method="post" action="${pageContext.request.contextPath}/logout">
        <input type="hidden" name="csrfToken" value="${csrfToken}">
        <button type="submit">Log out</button>
    </form>
</main></body>
</html>
<%-- Shows administrator home actions. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/page-start.jspf" %>
<h1>Administrator home</h1>
<p>Manage accounts and review event attendance.</p>
<p><a class="button-link" href="${pageContext.request.contextPath}/admin/users">Manage users</a></p>
<p><a class="button-link" href="${pageContext.request.contextPath}/admin/attendance">View attendance</a></p>
<%@ include file="/WEB-INF/views/fragments/page-end.jspf" %>
