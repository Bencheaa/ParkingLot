package com.parking.parkinglot.servlets.cars;

import com.parking.parkinglot.common.UserDto;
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
import java.util.List;

@WebServlet(name = "AddCar", value = "/AddCar")
@ServletSecurity(@HttpConstraint(rolesAllowed = {"WRITE_CARS"}))
public class AddCar extends HttpServlet {

    @Inject
    UserBean usersBean;

    @Inject
    CarsBean carsBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<UserDto> users = usersBean.findAllUsers();
        request.setAttribute("users", users);
        request.getRequestDispatcher("/WEB-INF/pages/cars/addCar.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String licensePlate = request.getParameter("license_plate");
        String parkingSpot = request.getParameter("parking_spot");
        Long userId = Long.parseLong(request.getParameter("owner_id"));

        try {
            carsBean.createCar(licensePlate, parkingSpot, userId);
        } catch (EJBException ex) {
            // the backend validation (Bean Validation / unique columns) rejected the data
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid car: license plate and parking spot need 3-100 characters and must be unique.");
            return;
        }

        response.sendRedirect(request.getContextPath() + "/Cars");
    }
}
