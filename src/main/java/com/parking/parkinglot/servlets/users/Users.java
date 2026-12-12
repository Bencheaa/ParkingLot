package com.parking.parkinglot.servlets.users;

import com.parking.parkinglot.common.UserDto;
import com.parking.parkinglot.ejb.InvoiceBean;
import com.parking.parkinglot.ejb.UserBean;
import jakarta.annotation.security.DeclareRoles;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.HttpMethodConstraint;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@WebServlet(name = "Users", value = "/Users")
@DeclareRoles({"READ_USERS", "WRITE_USERS", "INVOICING"})
@ServletSecurity(value = @HttpConstraint(rolesAllowed = {"READ_USERS"}),
        httpMethodConstraints = @HttpMethodConstraint(value = "POST", rolesAllowed = {"INVOICING"}))
public class Users extends HttpServlet {
    @Inject
    private UserBean userBean;

    @Inject
    private InvoiceBean invoiceBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws
            ServletException, IOException {
        List<UserDto> users = userBean.findAllUsers();
        request.setAttribute("users", users);
        // only users from the INVOICING group can see the invoicing data
        if (request.isUserInRole("INVOICING")) {
            request.setAttribute("invoices", userBean.findUsernamesByUserIds(invoiceBean.getUserIds()));
        }
        request.getRequestDispatcher("/WEB-INF/pages/users/users.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String[] selectedUserIds = request.getParameterValues("user_ids");
        if (selectedUserIds != null) {
            Set<Long> userIds = new HashSet<>();
            try {
                for (String selectedUserId : selectedUserIds) {
                    long userId = Long.parseLong(selectedUserId);
                    if (userId <= 0) {
                        throw new NumberFormatException();
                    }
                    userIds.add(userId);
                }
            } catch (NumberFormatException ex) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid user ID.");
                return;
            }
            invoiceBean.getUserIds().addAll(userIds);
        }
        response.sendRedirect(request.getContextPath() + "/Users");
    }
}
