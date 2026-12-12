package com.parking.parkinglot.servlets.users;

import com.parking.parkinglot.common.UserDto;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@WebServlet(name = "AddUser", value = "/AddUser")
@ServletSecurity(@HttpConstraint(rolesAllowed = {"WRITE_USERS"}))
public class AddUser extends HttpServlet {
    @Inject
    private UserBean usersBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("userGroups", UserBean.USER_GROUPS);
        request.getRequestDispatcher("/WEB-INF/pages/users/addUser.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String username = trim(request.getParameter("username"));
        String email = trim(request.getParameter("email"));
        String password = request.getParameter("password");
        String[] userGroups = request.getParameterValues("user_groups");
        List<String> groups = userGroups == null ? Collections.emptyList() : Arrays.asList(userGroups);

        List<String> errors = new ArrayList<>(usersBean.validateUser(null, username, email, groups));
        if (password == null || password.isEmpty()) {
            errors.add("The password is required.");
        }
        if (!errors.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("message", String.join(" ", errors));
            request.setAttribute("user", new UserDto(null, username, email));
            request.setAttribute("selectedGroups", groups);
            doGet(request, response);
            return;
        }

        usersBean.createUser(username, email, password, groups);
        response.sendRedirect(request.getContextPath() + "/Users");
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
