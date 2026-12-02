<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<t:pageTemplate pageTitle="Add Car Photo">
    <h1>Add Car Photo</h1>
    <p>License plate: <strong><c:out value="${car.licensePlate}"/></strong></p>
    <form method="POST" action="${pageContext.request.contextPath}/AddCarPhoto"
          enctype="multipart/form-data" class="needs-validation" novalidate>
        <div class="mb-3">
            <label for="file" class="form-label">Car photo</label>
            <input type="file" class="form-control" id="file" name="file"
                   accept="image/jpeg,image/png,image/gif,image/webp" aria-describedby="file_help" required>
            <div id="file_help" class="form-text">Choose a JPEG, PNG, GIF or WebP image (up to 5 MB). Uploading a photo replaces the current one.</div>
            <div class="invalid-feedback">Please choose a photo.</div>
        </div>
        <input type="hidden" name="car_id" value="${car.id}">
        <button type="submit" class="btn btn-primary">Save</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/Cars">Cancel</a>
    </form>
</t:pageTemplate>
