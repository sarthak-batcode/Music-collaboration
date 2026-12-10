package com.musiccollab.filter;

import com.musiccollab.model.User;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Protects all admin and musician pages.
 * - /admin/*    -> only logged-in users with role ADMIN
 * - /musician/* -> only logged-in users with role MUSICIAN or ADMIN
 */
@WebFilter(urlPatterns = {"/admin/*", "/musician/*"})
public class AuthFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest request,
                            HttpServletResponse response,
                            FilterChain chain)
            throws IOException, ServletException {

        HttpSession session = request.getSession(false);
        User user = (session == null) ? null : (User) session.getAttribute("user");

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login.html?error=loginRequired");
            return;
        }

        String path = request.getRequestURI().substring(request.getContextPath().length());

        if (path.startsWith("/admin/") && !"ADMIN".equals(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Admins only.");
            return;
        }

        chain.doFilter(request, response);
    }
}
