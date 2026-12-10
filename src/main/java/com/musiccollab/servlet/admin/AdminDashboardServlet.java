package com.musiccollab.servlet.admin;

import com.musiccollab.dao.ActivityDAO;
import com.musiccollab.dao.MusicFileDAO;
import com.musiccollab.dao.SettingsDAO;
import com.musiccollab.dao.UserDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final MusicFileDAO musicFileDAO = new MusicFileDAO();
    private final SettingsDAO settingsDAO = new SettingsDAO();
    private final ActivityDAO activityDAO = new ActivityDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("users", userDAO.getAllUsers());
        request.setAttribute("pendingFiles", musicFileDAO.getPendingFiles());
        request.setAttribute("settings", settingsDAO.getAllSettings());
        request.setAttribute("activities", activityDAO.getRecent(15));

        request.getRequestDispatcher("/WEB-INF/views/admin-dashboard.jsp")
                .forward(request, response);
    }
}
