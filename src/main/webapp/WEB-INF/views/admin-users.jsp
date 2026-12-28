<%-- Lists accounts and provides admin create, role, and disable forms. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/fragments/page-start.jspf" %>
<h1>Users</h1>
<c:if test="${param.created eq '1'}"><p class="notice">User created.</p></c:if>
<c:if test="${param.updated eq '1'}"><p class="notice">User updated.</p></c:if>
<c:if test="${param.error eq '1'}"><p class="error" role="alert">The user action could not be completed.</p></c:if>
<h2>Create user</h2>
<form method="post" action="${pageContext.request.contextPath}/admin/action" class="stack-form">
<input type="hidden" name="csrfToken" value="${csrfToken}"><input type="hidden" name="action" value="create">
<label>Username <input name="username" maxlength="64" required></label><label>Email <input type="email" name="email" maxlength="254" required></label>
<label>Temporary password <input type="password" name="password" required autocomplete="new-password"></label>
<label>Role <select name="role"><c:forEach var="role" items="${roles}"><option value="${role}"><c:out value="${role}" /></option></c:forEach></select></label><button type="submit">Create user</button></form>
<h2>Current accounts</h2><table><thead><tr><th>Username</th><th>Email</th><th>Role</th><th>Active</th><th>Actions</th></tr></thead><tbody>
<c:forEach var="user" items="${users}"><tr><td><c:out value="${user.username}" /></td><td><c:out value="${user.email}" /></td><td><c:out value="${user.role}" /></td><td><c:out value="${user.active}" /></td><td>
<form method="post" action="${pageContext.request.contextPath}/admin/action" class="inline-form"><input type="hidden" name="csrfToken" value="${csrfToken}"><input type="hidden" name="action" value="role"><input type="hidden" name="userId" value="${user.id}"><select name="role"><c:forEach var="role" items="${roles}"><option value="${role}" <c:if test="${user.role eq role.name()}">selected</c:if>><c:out value="${role}" /></option></c:forEach></select><button type="submit">Change role</button></form>
<c:if test="${user.active}"><form method="post" action="${pageContext.request.contextPath}/admin/action" class="inline-form"><input type="hidden" name="csrfToken" value="${csrfToken}"><input type="hidden" name="action" value="disable"><input type="hidden" name="userId" value="${user.id}"><button type="submit">Disable</button></form></c:if>
</td></tr></c:forEach></tbody></table>
<%@ include file="/WEB-INF/views/fragments/page-end.jspf" %>
