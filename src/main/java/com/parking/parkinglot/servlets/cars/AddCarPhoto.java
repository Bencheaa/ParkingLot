package com.parking.parkinglot.servlets.cars;

import com.parking.parkinglot.common.CarDto;
import com.parking.parkinglot.ejb.CarsBean;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

@WebServlet(name = "AddCarPhoto", value = "/AddCarPhoto")
@ServletSecurity(@HttpConstraint(rolesAllowed = {"WRITE_CARS"}))
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class AddCarPhoto extends HttpServlet {
    private static final List<String> PHOTO_TYPES = Arrays.asList(
            "image/jpeg", "image/png", "image/gif", "image/webp");

    @Inject
    private CarsBean carsBean;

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
        request.getRequestDispatcher("/WEB-INF/pages/cars/addCarPhoto.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Long carId;
        Part filePart;
        try {
            carId = parseId(request.getParameter("car_id"));
            filePart = request.getPart("file");
        } catch (IllegalStateException ex) {
            response.sendError(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE, "Photos must be at most 5 MB.");
            return;
        } catch (ServletException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "A multipart photo upload is required.");
            return;
        }
        if (carId == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid car ID.");
            return;
        }
        if (carsBean.findById(carId) == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Car not found.");
            return;
        }
        if (filePart == null || filePart.getSize() == 0 || filePart.getSubmittedFileName() == null
                || filePart.getSubmittedFileName().trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Choose a photo to upload.");
            return;
        }
        if (!PHOTO_TYPES.contains(filePart.getContentType())) {
            response.sendError(HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE, "Choose a JPEG, PNG, GIF or WebP photo.");
            return;
        }

        String filename = filePart.getSubmittedFileName().replace('\\', '/');
        filename = filename.substring(filename.lastIndexOf('/') + 1);
        try (InputStream input = filePart.getInputStream();
             ByteArrayOutputStream content = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) {
                content.write(buffer, 0, count);
            }
            carsBean.addPhotoToCar(carId, filename, filePart.getContentType(), content.toByteArray());
        }
        response.sendRedirect(request.getContextPath() + "/Cars");
    }

    private Long parseId(String value) {
        try {
            long id = Long.parseLong(value);
            return id > 0 ? id : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
