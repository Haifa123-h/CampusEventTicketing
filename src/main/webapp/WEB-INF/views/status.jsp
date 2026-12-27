<%-- Displays only the current database user count. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>User status</title>
</head>
<body>
    <main><c:out value="${userCount}" /></main>
</body>
</html>
