package com.parking.parkinglot.servlets.users;

import com.parking.parkinglot.common.UserDto;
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

@WebServlet(name = "EditUser", value = "/EditUser")
@ServletSecurity(@HttpConstraint(rolesAllowed = {"WRITE_USERS"}))
public class EditUser extends HttpServlet {

    @Inject
    private UserBean usersBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long userId = parseId(request.getParameter("id"));
        if (userId == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid user ID.");
            return;
        }
        UserDto user = usersBean.findById(userId);
        if (user == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "User not found.");
            return;
        }
        request.setAttribute("user", user);
        request.setAttribute("userGroups", AddUser.USER_GROUPS);
        request.setAttribute("selectedUserGroups", usersBean.findUserGroupsByUsername(user.getUsername()));
        request.getRequestDispatcher("/WEB-INF/pages/users/editUser.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Long userId = parseId(request.getParameter("id"));
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        // the password is optional: if it is left empty, the old password is kept
        String password = request.getParameter("password");
        String[] userGroups = request.getParameterValues("user_groups");
        List<String> groups = userGroups == null ? Collections.emptyList() : Arrays.asList(userGroups);

        if (userId == null || username == null || username.trim().isEmpty()
                || email == null || email.trim().isEmpty() || !AddUser.USER_GROUPS.containsAll(groups)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Enter a username and email, and select valid user groups.");
            return;
        }

        try {
            if (!usersBean.updateUser(userId, username.trim(), email.trim(), password, groups)) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "User not found.");
                return;
            }
        } catch (EJBException ex) {
            // the backend validation (Bean Validation / unique columns) rejected the data
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid user data.");
            return;
        }
        response.sendRedirect(request.getContextPath() + "/Users");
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
