<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<t:pageTemplate pageTitle="Users">
    <h1>Users</h1>
    <c:if test="${pageContext.request.isUserInRole('WRITE_USERS')}">
        <a href="${pageContext.request.contextPath}/AddUser" class="btn btn-primary btn-lg mb-3">Add User</a>
    </c:if>
    <div class="container text-center">
        <div class="row fw-bold">
            <div class="col">Username</div>
            <div class="col">Email</div>
        </div>
        <c:forEach var="user" items="${users}">
            <div class="row">
                <div class="col">
                    <c:out value="${user.username}" />
                </div>
                <div class="col">
                    <c:out value="${user.email}" />
                </div>
            </div>
        </c:forEach>
    </div>
</t:pageTemplate>
