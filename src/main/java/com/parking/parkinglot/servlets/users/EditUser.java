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
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@WebServlet(name = "EditUser", value = "/EditUser")
@ServletSecurity(@HttpConstraint(rolesAllowed = {"WRITE_USERS"}))
public class EditUser extends HttpServlet {
    @Inject
    private UserBean userBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long userId = parseId(request.getParameter("id"));
        if (userId == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid user ID.");
            return;
        }

        UserDto user = userBean.findById(userId);
        if (user == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "User not found.");
            return;
        }

        showForm(request, response, user, userBean.findUserGroupsByUsername(user.getUsername()));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Long userId = parseId(request.getParameter("id"));
        if (userId == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid user ID.");
            return;
        }
        String username = trim(request.getParameter("username"));
        String email = trim(request.getParameter("email"));
        String password = request.getParameter("password");
        String[] userGroups = request.getParameterValues("user_groups");
        List<String> groups = userGroups == null ? Collections.emptyList() : Arrays.asList(userGroups);

        List<String> errors = userBean.validateUser(userId, username, email, groups);
        if (!errors.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("message", String.join(" ", errors));
            showForm(request, response, new UserDto(userId, username, email), groups);
            return;
        }

        // An empty password field keeps the current password
        if (!userBean.updateUser(userId, username, email, password, groups)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "User not found.");
            return;
        }

        response.sendRedirect(request.getContextPath() + "/Users");
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, UserDto user,
                          Collection<String> selectedGroups) throws ServletException, IOException {
        request.setAttribute("user", user);
        request.setAttribute("selectedGroups", selectedGroups);
        request.setAttribute("userGroups", UserBean.USER_GROUPS);
        request.getRequestDispatcher("/WEB-INF/pages/users/editUser.jsp").forward(request, response);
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
