package com.glowcart.filter;

import com.glowcart.dao.CartDAO;
import com.glowcart.dao.CategoryDAO;
import com.glowcart.dao.UserDAO;
import com.glowcart.dao.WishlistDAO;
import com.glowcart.model.User;
import java.io.IOException;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/** Loads the data that every customer page needs: menu categories, cart count and wishlist. */
public class StoreDataFilter extends HttpFilter {

    private static final long serialVersionUID = 1L;

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final CartDAO cartDAO = new CartDAO();
    private final WishlistDAO wishlistDAO = new WishlistDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        // If the database was created again, the logged-in customer may no longer exist
        if (user != null && userDAO.findById(user.getUserId()) == null) {
            session.removeAttribute("user");
            user = null;
        }

        // Only GET requests show a page. POST requests save something and then redirect.
        if (request.getMethod().equals("GET")) {
            request.setAttribute("categories", categoryDAO.findAll());
            if (user != null) {
                request.setAttribute("cartCount", cartDAO.countUnits(user.getUserId()));
                request.setAttribute("wishlistIds", wishlistDAO.findProductIds(user.getUserId()));
            }
            // The address of this page, so buttons on it can come back here
            String query = request.getQueryString();
            request.setAttribute("currentPath", request.getServletPath() + (query == null ? "" : "?" + query));
        }
        chain.doFilter(request, response);
    }
}
