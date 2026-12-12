package com.parking.parkinglot.servlets.users;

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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@WebServlet(name = "AddUser", value = "/AddUser")
@ServletSecurity(@HttpConstraint(rolesAllowed = {"WRITE_USERS"}))
public class AddUser extends HttpServlet {
    // also used by EditUser (same package)
    static final List<String> USER_GROUPS = Collections.unmodifiableList(
            Arrays.asList("READ_CARS", "WRITE_CARS", "READ_USERS", "WRITE_USERS", "INVOICING"));

    @Inject
    private UserBean usersBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("userGroups", USER_GROUPS);
        request.getRequestDispatcher("/WEB-INF/pages/users/addUser.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String[] userGroups = request.getParameterValues("user_groups");
        List<String> groups = userGroups == null ? Collections.emptyList() : Arrays.asList(userGroups);

        if (username == null || username.trim().isEmpty() || email == null || email.trim().isEmpty()
                || password == null || password.isEmpty() || !USER_GROUPS.containsAll(groups)) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("message", "Enter a username, email and password, and select valid user groups.");
            doGet(request, response);
            return;
        }

        try {
            usersBean.createUser(username.trim(), email.trim(), password, groups);
        } catch (EJBException ex) {
            // the backend validation (Bean Validation / unique columns) rejected the data
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("message", "Invalid data: check the email and that the username or email is not already used.");
            doGet(request, response);
            return;
        }
        response.sendRedirect(request.getContextPath() + "/Users");
    }
}
