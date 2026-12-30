package com.glowcart.filter;

import com.glowcart.util.WebUtil;
import java.io.IOException;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Allows cart, wishlist, checkout and order pages only for logged-in customers. */
public class CustomerAuthFilter extends HttpFilter {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (request.getSession().getAttribute("user") == null) {
            // Remember where the visitor wanted to go, then ask for a login
            String path;
            if (request.getMethod().equals("GET")) {
                String query = request.getQueryString();
                path = request.getServletPath() + (query == null ? "" : "?" + query);
            } else {
                path = WebUtil.getReturnPath(request, "/home");
            }
            request.getSession().setAttribute("pathAfterLogin", path);
            WebUtil.error(request, "Please log in to continue.");
            WebUtil.redirect(request, response, "/login");
            return;
        }
        // Private pages must not stay in the browser cache after logout
        response.setHeader("Cache-Control", "no-store");
        chain.doFilter(request, response);
    }
}
