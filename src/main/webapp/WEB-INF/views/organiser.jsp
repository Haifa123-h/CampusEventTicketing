<%-- Shows the organiser role placeholder and CSRF-protected logout form. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="en">
<head><meta charset="UTF-8"><title>Organiser area</title></head>
<body><main><h1>Organiser area</h1><p>Signed in as <c:out value="${currentUser.username}" /></p>
    <form method="post" action="${pageContext.request.contextPath}/logout">
        <input type="hidden" name="csrfToken" value="${csrfToken}">
        <button type="submit">Log out</button>
    </form>
</main></body>
</html>
