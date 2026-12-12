<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<t:pageTemplate pageTitle="Cars">
    <h1>Cars</h1>
    <c:if test="${pageContext.request.isUserInRole('WRITE_CARS')}">
        <a href="${pageContext.request.contextPath}/AddCar" class="btn btn-primary btn-lg">Add Car</a>
    </c:if>
    <form method="POST" action="${pageContext.request.contextPath}/Cars">
        <c:if test="${pageContext.request.isUserInRole('WRITE_CARS')}">
            <button type="submit" class="btn btn-danger my-3">Delete selected cars</button>
        </c:if>
        <div class="container text-center">
            <c:forEach var="car" items="${cars}">
                <div class="row align-items-center mb-2">
                    <c:if test="${pageContext.request.isUserInRole('WRITE_CARS')}">
                        <div class="col-auto">
                            <input type="checkbox" class="form-check-input" name="car_ids"
                                   id="car_${car.id}" value="${car.id}">
                            <label class="visually-hidden" for="car_${car.id}">Select <c:out value="${car.licensePlate}"/></label>
                        </div>
                    </c:if>
                    <div class="col">
                        <c:out value="${car.licensePlate}"/>
                    </div>
                    <div class="col">
                        <c:out value="${car.parkingSpot}"/>
                    </div>
                    <div class="col">
                        <c:out value="${car.ownerName}"/>
                    </div>
                    <div class="col">
                        <img src="${pageContext.request.contextPath}/CarPhotos?id=${car.id}"
                             alt="Photo of <c:out value='${car.licensePlate}'/>" class="img-thumbnail"
                             style="max-width: 150px; max-height: 100px;" loading="lazy">
                    </div>
                    <c:if test="${pageContext.request.isUserInRole('WRITE_CARS')}">
                        <div class="col">
                            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/EditCar?id=${car.id}">Edit Car</a>
                        </div>
                        <div class="col">
                            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/AddCarPhoto?id=${car.id}">Add Photo</a>
                        </div>
                    </c:if>
                </div>
            </c:forEach>
        </div>
    </form>
    <h5>Free parking spots: ${numberOfFreeParkingSpots}</h5>
</t:pageTemplate>
