package com.parking.parkinglot.servlets.cars;

import com.parking.parkinglot.common.CarDto;
import com.parking.parkinglot.ejb.CarsBean;
import com.parking.parkinglot.ejb.UserBean;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "EditCar", value = "/EditCar")
@ServletSecurity(@HttpConstraint(rolesAllowed = {"WRITE_CARS"}))
public class EditCar extends HttpServlet {

    @Inject
    CarsBean carsBean;

    @Inject
    UserBean usersBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Long carId = parseId(request.getParameter("id"));
        if (carId == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid car ID.");
            return;
        }

        CarDto car = carsBean.findById(carId);
        if (car == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Car not found.");
            return;
        }

        showForm(request, response, car);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long carId = parseId(request.getParameter("id"));
        if (carId == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid car ID.");
            return;
        }
        Long ownerId = parseId(request.getParameter("owner_id"));
        String licensePlate = trim(request.getParameter("license_plate"));
        String parkingSpot = trim(request.getParameter("parking_spot"));

        List<String> errors = carsBean.validateCar(carId, licensePlate, parkingSpot, ownerId);
        if (!errors.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("message", String.join(" ", errors));
            showForm(request, response, new CarDto(carId, licensePlate, parkingSpot, null, ownerId));
            return;
        }

        if (!carsBean.updateCar(carId, licensePlate, parkingSpot, ownerId)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Car or owner not found.");
            return;
        }

        response.sendRedirect(request.getContextPath() + "/Cars");
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, CarDto car)
            throws ServletException, IOException {
        request.setAttribute("car", car);
        request.setAttribute("users", usersBean.findAllUsers());
        request.getRequestDispatcher("/WEB-INF/pages/cars/editCar.jsp").forward(request, response);
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private Long parseId(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
