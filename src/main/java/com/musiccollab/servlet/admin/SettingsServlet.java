package com.musiccollab.servlet.admin;

import com.musiccollab.dao.ActivityDAO;
import com.musiccollab.dao.SettingsDAO;
import com.musiccollab.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Admin - System Settings.
 * Input:  configuration settings (system preferences, access controls)
 * Output: confirmation message for successful settings update
 */
@WebServlet("/admin/settings")
public class SettingsServlet extends HttpServlet {

    private final SettingsDAO settingsDAO = new SettingsDAO();
    private final ActivityDAO activityDAO = new ActivityDAO();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        User admin = (User) request.getSession().getAttribute("user");

        boolean ok = true;
        ok &= settingsDAO.saveSetting("platform_name",
                valueOrDefault(request.getParameter("platform_name"), "MusicCollab"));
        ok &= settingsDAO.saveSetting("registration_open",
                "true".equals(request.getParameter("registration_open")) ? "true" : "false");
        ok &= settingsDAO.saveSetting("max_upload_mb",
                valueOrDefault(request.getParameter("max_upload_mb"), "25"));
        ok &= settingsDAO.saveSetting("auto_approve_uploads",
                "true".equals(request.getParameter("auto_approve_uploads")) ? "true" : "false");

        String msg = ok ? "Settings updated successfully."
                        : "Some settings could not be saved.";
        if (ok) activityDAO.log(admin.getId(), "Admin updated system settings");

        response.sendRedirect(request.getContextPath()
                + "/admin/dashboard?msg=" + java.net.URLEncoder.encode(msg, "UTF-8"));
    }

    private String valueOrDefault(String v, String def) {
        return (v == null || v.isBlank()) ? def : v.trim();
    }
}
