package com.musiccollab.servlet.musician;

import com.musiccollab.dao.ActivityDAO;
import com.musiccollab.dao.MusicFileDAO;
import com.musiccollab.dao.PortfolioDAO;
import com.musiccollab.dao.ProjectDAO;
import com.musiccollab.dao.UserDAO;
import com.musiccollab.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/musician/dashboard")
public class MusicianDashboardServlet extends HttpServlet {

    private final ProjectDAO projectDAO = new ProjectDAO();
    private final MusicFileDAO musicFileDAO = new MusicFileDAO();
    private final PortfolioDAO portfolioDAO = new PortfolioDAO();
    private final ActivityDAO activityDAO = new ActivityDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        User user = (User) request.getSession().getAttribute("user");

        request.setAttribute("projects", projectDAO.getProjectsForUser(user.getId()));
        request.setAttribute("files", musicFileDAO.getFilesForUserProjects(user.getId()));
        request.setAttribute("portfolio", portfolioDAO.getItemsForMusician(user.getId()));
        request.setAttribute("notifications", activityDAO.getNotificationsForUser(user.getId(), 10));
        request.setAttribute("musicians", userDAO.getAllMusicians());

        request.getRequestDispatcher("/WEB-INF/views/musician-dashboard.jsp")
                .forward(request, response);
    }
}
