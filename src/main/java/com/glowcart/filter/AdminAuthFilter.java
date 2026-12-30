package com.glowcart.filter;

import com.glowcart.util.WebUtil;
import java.io.IOException;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Allows /admin/* pages only for a logged-in admin. The admin login page stays open. */
public class AdminAuthFilter extends HttpFilter {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        boolean loginPage = request.getServletPath().equals("/admin/login");
        boolean loggedIn = request.getSession().getAttribute("admin") != null;
        if (!loginPage && !loggedIn) {
            WebUtil.redirect(request, response, "/admin/login");
            return;
        }
        response.setHeader("Cache-Control", "no-store");
        chain.doFilter(request, response);
    }
}
