<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<t:pageTemplate pageTitle="Users">
    <h1>Users</h1>
    <c:if test="${pageContext.request.isUserInRole('WRITE_USERS')}">
        <a href="${pageContext.request.contextPath}/AddUser" class="btn btn-primary btn-lg mb-3">Add User</a>
    </c:if>
    <form method="POST" action="${pageContext.request.contextPath}/Users">
        <c:if test="${pageContext.request.isUserInRole('INVOICING')}">
            <button type="submit" class="btn btn-primary mb-3">Invoice</button>
        </c:if>
        <div class="container text-center">
            <div class="row fw-bold">
                <c:if test="${pageContext.request.isUserInRole('INVOICING')}">
                    <div class="col-auto"><span class="visually-hidden">Select users</span></div>
                </c:if>
                <div class="col">Username</div>
                <div class="col">Email</div>
                <c:if test="${pageContext.request.isUserInRole('WRITE_USERS')}">
                    <div class="col"><span class="visually-hidden">Actions</span></div>
                </c:if>
            </div>
            <c:forEach var="user" items="${users}">
                <div class="row align-items-center mb-2">
                    <c:if test="${pageContext.request.isUserInRole('INVOICING')}">
                        <div class="col-auto">
                            <input type="checkbox" class="form-check-input" name="user_ids"
                                   id="user_${user.id}" value="${user.id}">
                            <label class="visually-hidden" for="user_${user.id}">Invoice <c:out value="${user.username}"/></label>
                        </div>
                    </c:if>
                    <div class="col"><c:out value="${user.username}"/></div>
                    <div class="col"><c:out value="${user.email}"/></div>
                    <c:if test="${pageContext.request.isUserInRole('WRITE_USERS')}">
                        <div class="col">
                            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/EditUser?id=${user.id}">Edit User</a>
                        </div>
                    </c:if>
                </div>
            </c:forEach>
        </div>
    </form>
    <c:if test="${pageContext.request.isUserInRole('INVOICING') and not empty invoices}">
        <h2 class="mt-4">Invoices</h2>
        <c:forEach var="username" items="${invoices}" varStatus="status">
            <div>${status.index + 1}. <c:out value="${username}"/></div>
        </c:forEach>
    </c:if>
</t:pageTemplate>
