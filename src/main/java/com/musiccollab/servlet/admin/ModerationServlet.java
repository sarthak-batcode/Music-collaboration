package com.musiccollab.servlet.admin;

import com.musiccollab.dao.ActivityDAO;
import com.musiccollab.dao.MusicFileDAO;
import com.musiccollab.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Admin - Content Moderation.
 * Input:  content (music file) id + decision
 * Output: content approval status (approved / rejected)
 */
@WebServlet("/admin/moderation")
public class ModerationServlet extends HttpServlet {

    private final MusicFileDAO musicFileDAO = new MusicFileDAO();
    private final ActivityDAO activityDAO = new ActivityDAO();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        User admin = (User) request.getSession().getAttribute("user");

        int fileId = Integer.parseInt(request.getParameter("fileId"));
        String decision = request.getParameter("decision"); // APPROVED or REJECTED

        String msg;
        if ("APPROVED".equals(decision) || "REJECTED".equals(decision)) {
            boolean ok = musicFileDAO.updateStatus(fileId, decision);
            msg = ok ? "Content #" + fileId + " " + decision.toLowerCase() + "."
                     : "Could not update content status.";
            if (ok) activityDAO.log(admin.getId(),
                    "Admin " + decision.toLowerCase() + " content #" + fileId);
        } else {
            msg = "Invalid decision.";
        }

        response.sendRedirect(request.getContextPath()
                + "/admin/dashboard?msg=" + java.net.URLEncoder.encode(msg, "UTF-8"));
    }
}
