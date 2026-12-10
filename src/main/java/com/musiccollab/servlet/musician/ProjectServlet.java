package com.musiccollab.servlet.musician;

import com.musiccollab.dao.ActivityDAO;
import com.musiccollab.dao.ProjectDAO;
import com.musiccollab.model.Project;
import com.musiccollab.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Date;

/**
 * Musician - Project Collaboration.
 * Input:  project details (description, collaborators, deadlines)
 * Output: collaboration updates (new contributions, status changes)
 */
@WebServlet("/musician/projects")
public class ProjectServlet extends HttpServlet {

    private final ProjectDAO projectDAO = new ProjectDAO();
    private final ActivityDAO activityDAO = new ActivityDAO();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        User user = (User) request.getSession().getAttribute("user");
        String action = request.getParameter("action");
        String msg;

        switch (action == null ? "" : action) {

            case "create" -> {
                Project p = new Project();
                p.setTitle(request.getParameter("title"));
                p.setDescription(request.getParameter("description"));
                p.setOwnerId(user.getId());

                String deadline = request.getParameter("deadline");
                if (deadline != null && !deadline.isBlank()) {
                    p.setDeadline(Date.valueOf(deadline));
                }

                int id = projectDAO.createProject(p);
                msg = (id > 0) ? "Project created successfully."
                               : "Could not create project.";
                if (id > 0) activityDAO.log(user.getId(),
                        user.getName() + " created project \"" + p.getTitle() + "\"");
            }

            case "addCollaborator" -> {
                int projectId = Integer.parseInt(request.getParameter("projectId"));
                int collaboratorId = Integer.parseInt(request.getParameter("collaboratorId"));
                boolean ok = projectDAO.addCollaborator(projectId, collaboratorId);
                msg = ok ? "Collaborator added to the project."
                         : "Collaborator was already on the project.";
                if (ok) activityDAO.log(user.getId(),
                        user.getName() + " added a collaborator to project #" + projectId);
            }

            case "updateStatus" -> {
                int projectId = Integer.parseInt(request.getParameter("projectId"));
                String status = request.getParameter("status");
                boolean ok = ("ACTIVE".equals(status) || "COMPLETED".equals(status)
                        || "ON_HOLD".equals(status)) && projectDAO.updateStatus(projectId, status);
                msg = ok ? "Project status changed to " + status + "."
                         : "Could not change project status.";
                if (ok) activityDAO.log(user.getId(),
                        user.getName() + " changed project #" + projectId + " status to " + status);
            }

            default -> msg = "Unknown action.";
        }

        response.sendRedirect(request.getContextPath()
                + "/musician/dashboard?msg=" + java.net.URLEncoder.encode(msg, "UTF-8"));
    }
}
