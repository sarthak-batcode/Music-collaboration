package com.musiccollab.servlet.musician;

import com.musiccollab.dao.ActivityDAO;
import com.musiccollab.dao.PortfolioDAO;
import com.musiccollab.model.PortfolioItem;
import com.musiccollab.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Musician - Manage Music Portfolio.
 * Input:  portfolio details (songs, albums, updates)
 * Output: portfolio updates (new additions, changes)
 */
@WebServlet("/musician/portfolio")
public class PortfolioServlet extends HttpServlet {

    private final PortfolioDAO portfolioDAO = new PortfolioDAO();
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

            case "add" -> {
                PortfolioItem item = readItem(request, user);
                boolean ok = portfolioDAO.addItem(item);
                msg = ok ? "\"" + item.getTitle() + "\" added to your portfolio."
                         : "Could not add the portfolio item.";
                if (ok) activityDAO.log(user.getId(),
                        user.getName() + " added \"" + item.getTitle() + "\" to their portfolio");
            }

            case "update" -> {
                PortfolioItem item = readItem(request, user);
                item.setId(Integer.parseInt(request.getParameter("id")));
                boolean ok = portfolioDAO.updateItem(item);
                msg = ok ? "Portfolio item updated."
                         : "Could not update the portfolio item.";
                if (ok) activityDAO.log(user.getId(),
                        user.getName() + " updated portfolio item #" + item.getId());
            }

            case "delete" -> {
                int id = Integer.parseInt(request.getParameter("id"));
                boolean ok = portfolioDAO.deleteItem(id, user.getId());
                msg = ok ? "Portfolio item removed."
                         : "Could not remove the portfolio item.";
                if (ok) activityDAO.log(user.getId(),
                        user.getName() + " removed portfolio item #" + id);
            }

            default -> msg = "Unknown action.";
        }

        response.sendRedirect(request.getContextPath()
                + "/musician/dashboard?msg=" + java.net.URLEncoder.encode(msg, "UTF-8"));
    }

    private PortfolioItem readItem(HttpServletRequest request, User user) {
        PortfolioItem item = new PortfolioItem();
        item.setMusicianId(user.getId());
        item.setType("ALBUM".equals(request.getParameter("type")) ? "ALBUM" : "SONG");
        item.setTitle(request.getParameter("title"));
        item.setGenre(request.getParameter("genre"));
        String year = request.getParameter("releaseYear");
        item.setReleaseYear((year == null || year.isBlank())
                ? java.time.Year.now().getValue()
                : Integer.parseInt(year));
        item.setDescription(request.getParameter("description"));
        return item;
    }
}
