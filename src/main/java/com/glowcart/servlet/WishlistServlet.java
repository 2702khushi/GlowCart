package com.glowcart.servlet;

import com.glowcart.dao.ProductDAO;
import com.glowcart.dao.WishlistDAO;
import com.glowcart.model.Product;
import com.glowcart.model.User;
import com.glowcart.util.ValidationUtil;
import com.glowcart.util.WebUtil;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Shows the wishlist and handles its add and remove buttons. */
@WebServlet("/wishlist")
public class WishlistServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final WishlistDAO wishlistDAO = new WishlistDAO();
    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        request.setAttribute("products", productDAO.findWishlist(user.getUserId()));
        WebUtil.show(request, response, "wishlist");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        String action = ValidationUtil.clean(request.getParameter("action"));
        int productId = ValidationUtil.parseInt(request.getParameter("productId"), 0);
        Product product = productDAO.findById(productId);

        if (action.equals("remove")) {
            wishlistDAO.remove(user.getUserId(), productId);
            WebUtil.success(request, "Removed from your wishlist.");
        } else if (product == null || !product.isActive()) {
            WebUtil.error(request, "This product is no longer available.");
        } else if (action.equals("add")) {
            wishlistDAO.add(user.getUserId(), productId);
            WebUtil.success(request, product.getProductName() + " saved to your wishlist.");
        }
        WebUtil.redirect(request, response, WebUtil.getReturnPath(request, "/wishlist"));
    }
}
