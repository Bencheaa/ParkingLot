<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<t:pageTemplate pageTitle="Sign in">
    <h1>Sign in</h1>
    <c:if test="${not empty message}">
        <div class="alert alert-danger" role="alert"><c:out value="${message}"/></div>
    </c:if>
    <form method="POST" action="${pageContext.request.contextPath}/j_security_check"
          class="needs-validation" novalidate>
        <div class="mb-3">
            <label for="j_username" class="form-label">Username</label>
            <input type="text" class="form-control" id="j_username" name="j_username"
                   autocomplete="username" required autofocus>
            <div class="invalid-feedback">Please enter your username.</div>
        </div>
        <div class="mb-3">
            <label for="j_password" class="form-label">Password</label>
            <input type="password" class="form-control" id="j_password" name="j_password"
                   autocomplete="current-password" required>
            <div class="invalid-feedback">Please enter your password.</div>
        </div>
        <button type="submit" class="btn btn-primary">Sign in</button>
    </form>
</t:pageTemplate>
