<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<t:pageTemplate pageTitle="Edit User">
    <h1>Edit User</h1>
    <c:if test="${not empty message}">
        <div class="alert alert-danger" role="alert"><c:out value="${message}"/></div>
    </c:if>
    <form method="POST" action="${pageContext.request.contextPath}/EditUser" class="needs-validation" novalidate>
        <input type="hidden" name="id" value="${user.id}">
        <div class="mb-3">
            <label for="username" class="form-label">Username</label>
            <input type="text" class="form-control" id="username" name="username" autocomplete="username"
                   value="<c:out value='${user.username}'/>" maxlength="100" required>
            <div class="invalid-feedback">Please enter a username.</div>
        </div>
        <div class="mb-3">
            <label for="email" class="form-label">Email</label>
            <input type="email" class="form-control" id="email" name="email" autocomplete="email"
                   value="<c:out value='${user.email}'/>" maxlength="100" required>
            <div class="invalid-feedback">Please enter a valid email address.</div>
        </div>
        <div class="mb-3">
            <label for="password" class="form-label">Password</label>
            <input type="password" class="form-control" id="password" name="password" autocomplete="new-password"
                   aria-describedby="password_help">
            <div id="password_help" class="form-text">Leave empty to keep the current password.</div>
        </div>
        <div class="mb-3">
            <label for="user_groups" class="form-label">User groups</label>
            <select class="form-select" id="user_groups" name="user_groups" multiple size="5">
                <c:forEach var="userGroup" items="${userGroups}">
                    <option value="${userGroup}" ${not empty selectedGroups and selectedGroups.contains(userGroup) ? 'selected' : ''}><c:out value="${userGroup}"/></option>
                </c:forEach>
            </select>
        </div>
        <button type="submit" class="btn btn-primary">Save</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/Users">Cancel</a>
    </form>
</t:pageTemplate>
