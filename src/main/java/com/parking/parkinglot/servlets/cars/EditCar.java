package com.parking.parkinglot.servlets.cars;

import com.parking.parkinglot.common.CarDto;
import com.parking.parkinglot.ejb.CarsBean;
import com.parking.parkinglot.ejb.UserBean;
import jakarta.ejb.EJBException;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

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

        request.setAttribute("car", car);
        request.setAttribute("users", usersBean.findAllUsers());
        request.getRequestDispatcher("/WEB-INF/pages/cars/editCar.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long carId = parseId(request.getParameter("id"));
        Long ownerId = parseId(request.getParameter("owner_id"));
        String licensePlate = request.getParameter("license_plate");
        String parkingSpot = request.getParameter("parking_spot");
        if (carId == null || ownerId == null || licensePlate == null || licensePlate.trim().isEmpty()
                || parkingSpot == null || parkingSpot.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "All car details are required.");
            return;
        }

        try {
            if (!carsBean.updateCar(carId, licensePlate.trim(), parkingSpot.trim(), ownerId)) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Car or owner not found.");
                return;
            }
        } catch (EJBException ex) {
            // the backend validation (Bean Validation / unique columns) rejected the data
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid car: license plate and parking spot need 3-100 characters and must be unique.");
            return;
        }

        response.sendRedirect(request.getContextPath() + "/Cars");
    }

    private Long parseId(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
