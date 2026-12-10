package com.musiccollab.servlet.musician;

import com.musiccollab.dao.ActivityDAO;
import com.musiccollab.dao.MusicFileDAO;
import com.musiccollab.dao.ProjectDAO;
import com.musiccollab.dao.UserDAO;
import com.musiccollab.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Musician - My Space (personal page).
 * Shows:  music the user is working on (own projects + uploaded files),
 *         music the user collaborated on (projects of other people),
 *         personal info (editable name / email / password).
 */
@WebServlet("/musician/my-space")
public class MySpaceServlet extends HttpServlet {

    private final ProjectDAO projectDAO = new ProjectDAO();
    private final MusicFileDAO musicFileDAO = new MusicFileDAO();
    private final UserDAO userDAO = new UserDAO();
    private final ActivityDAO activityDAO = new ActivityDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        User sessionUser = (User) request.getSession().getAttribute("user");

        // reload from the database so "member since" and edits are always current
        User me = userDAO.getUserById(sessionUser.getId());
        if (me == null) {
            me = sessionUser;
        }

        request.setAttribute("me", me);
        request.setAttribute("ownedProjects", projectDAO.getProjectsOwnedBy(me.getId()));
        request.setAttribute("joinedProjects", projectDAO.getProjectsCollaboratedBy(me.getId()));
        request.setAttribute("myFiles", musicFileDAO.getFilesUploadedBy(me.getId()));

        request.getRequestDispatcher("/WEB-INF/views/my-space.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        User user = (User) request.getSession().getAttribute("user");
        String action = request.getParameter("action");

        String msg = null;
        String err = null;

        switch (action == null ? "" : action) {

            case "updateProfile" -> {
                String name = trim(request.getParameter("name"));
                String email = trim(request.getParameter("email"));

                if (name.isEmpty() || name.length() > 100) {
                    err = "Name is required (max 100 characters).";
                } else if (email.length() > 150 || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                    err = "Please enter a valid email address.";
                } else {
                    int result = userDAO.updateProfile(user.getId(), name, email);
                    if (result == UserDAO.PROFILE_OK) {
                        // keep the logged-in session in sync with the database
                        User fresh = userDAO.getUserById(user.getId());
                        if (fresh != null) {
                            request.getSession().setAttribute("user", fresh);
                        }
                        activityDAO.log(user.getId(), name + " updated their profile");
                        msg = "Your personal info was updated.";
                    } else if (result == UserDAO.PROFILE_EMAIL_TAKEN) {
                        err = "That email is already used by another account.";
                    } else {
                        err = "Could not update your profile. Please try again.";
                    }
                }
            }

            case "changePassword" -> {
                String current = request.getParameter("currentPassword");
                String next = request.getParameter("newPassword");
                String confirm = request.getParameter("confirmPassword");

                if (current == null || next == null || confirm == null
                        || current.isEmpty() || next.isEmpty()) {
                    err = "Please fill in all password fields.";
                } else if (next.length() < 6) {
                    err = "The new password must be at least 6 characters.";
                } else if (!next.equals(confirm)) {
                    err = "The new password and its confirmation do not match.";
                } else if (!userDAO.checkPassword(user.getId(), current)) {
                    err = "Your current password is not correct.";
                } else if (userDAO.updatePassword(user.getId(), next)) {
                    activityDAO.log(user.getId(), user.getName() + " changed their password");
                    msg = "Your password was changed.";
                } else {
                    err = "Could not change your password. Please try again.";
                }
            }

            default -> err = "Unknown action.";
        }

        String param = (err != null)
                ? "err=" + URLEncoder.encode(err, StandardCharsets.UTF_8)
                : "msg=" + URLEncoder.encode(msg, StandardCharsets.UTF_8);

        response.sendRedirect(request.getContextPath() + "/musician/my-space?" + param);
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
