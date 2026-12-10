package com.musiccollab.servlet.admin;

import com.musiccollab.dao.ActivityDAO;
import com.musiccollab.dao.UserDAO;
import com.musiccollab.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Admin - User Management.
 * Input:  user details (name, email, role)
 * Output: confirmation message for create / update / delete
 */
@WebServlet("/admin/users")
public class UserManagementServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final ActivityDAO activityDAO = new ActivityDAO();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        User admin = (User) request.getSession().getAttribute("user");
        String action = request.getParameter("action");
        String msg;

        switch (action == null ? "" : action) {

            case "create" -> {
                User u = new User(
                        request.getParameter("name"),
                        request.getParameter("email"),
                        request.getParameter("password"),
                        request.getParameter("role"));
                boolean ok = userDAO.registerUser(u);
                msg = ok ? "User created successfully."
                         : "Could not create user (email may already exist).";
                if (ok) activityDAO.log(admin.getId(),
                        "Admin created user " + u.getEmail());
            }

            case "update" -> {
                User u = new User();
                u.setId(Integer.parseInt(request.getParameter("id")));
                u.setName(request.getParameter("name"));
                u.setEmail(request.getParameter("email"));
                u.setRole(request.getParameter("role"));
                boolean ok = userDAO.updateUser(u);
                msg = ok ? "User updated successfully."
                         : "Could not update user.";
                if (ok) activityDAO.log(admin.getId(),
                        "Admin updated user #" + u.getId());
            }

            case "delete" -> {
                int id = Integer.parseInt(request.getParameter("id"));
                boolean ok = userDAO.deleteUser(id);
                msg = ok ? "User deleted successfully."
                         : "Could not delete user.";
                if (ok) activityDAO.log(admin.getId(),
                        "Admin deleted user #" + id);
            }

            default -> msg = "Unknown action.";
        }

        response.sendRedirect(request.getContextPath()
                + "/admin/dashboard?msg=" + java.net.URLEncoder.encode(msg, "UTF-8"));
    }
}
