package com.musiccollab.servlet;

import com.musiccollab.dao.ActivityDAO;
import com.musiccollab.dao.UserDAO;
import com.musiccollab.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final ActivityDAO activityDAO = new ActivityDAO();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (email == null || password == null
                || email.isBlank() || password.isBlank()) {
            response.sendRedirect("login.html?error=missing");
            return;
        }

        User user = userDAO.login(email.trim(), password);

        if (user == null) {
            response.sendRedirect("login.html?error=invalid");
            return;
        }

        HttpSession session = request.getSession(true);
        session.setAttribute("user", user);

        activityDAO.log(user.getId(), user.getName() + " logged in");

        if ("ADMIN".equals(user.getRole())) {
            response.sendRedirect("admin/dashboard");
        } else {
            response.sendRedirect("musician/dashboard");
        }
    }
}
