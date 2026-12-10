package com.musiccollab.servlet;

import com.musiccollab.dao.SettingsDAO;
import com.musiccollab.dao.UserDAO;
import com.musiccollab.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final SettingsDAO settingsDAO = new SettingsDAO();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // respect the admin's "registration open" system setting
        if (!"true".equals(settingsDAO.getSetting("registration_open", "true"))) {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().println(
                    "<h2>Registration is currently closed.</h2>"
                            + "<p>Please try again later.</p>");
            return;
        }

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (name == null || email == null || password == null
                || name.isBlank() || email.isBlank() || password.isBlank()) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Please fill in all fields."
            );
            return;
        }

        User user = new User();
        user.setName(name.trim());
        user.setEmail(email.trim());
        user.setPassword(password);
        user.setRole("MUSICIAN");

        boolean registered = userDAO.registerUser(user);

        if (registered) {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().println(
                    "<h2>Registration successful!</h2>"
                            + "<p>Your MusicCollab account has been created.</p>"
                            + "<p><a href=\"login.html\">Click here to log in</a></p>"
            );
        } else {
            response.setContentType("text/html;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println(
                    "<h2>Registration failed.</h2>"
                            + "<p>Please check your details or try again "
                            + "(the email may already be registered).</p>"
            );
        }
    }
}
