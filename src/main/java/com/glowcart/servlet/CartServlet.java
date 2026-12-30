package com.glowcart.servlet;

import com.glowcart.dao.CartDAO;
import com.glowcart.dao.ProductDAO;
import com.glowcart.model.CartItem;
import com.glowcart.model.Product;
import com.glowcart.model.User;
import com.glowcart.util.ValidationUtil;
import com.glowcart.util.WebUtil;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Shows the cart and handles its add, update and remove buttons. */
@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final CartDAO cartDAO = new CartDAO();
    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        List<CartItem> items = cartDAO.findByUser(user.getUserId());
        boolean canCheckout = !items.isEmpty();
        for (CartItem item : items) {
            if (!item.isAvailable()) {
                canCheckout = false;
            }
        }
        request.setAttribute("items", items);
        request.setAttribute("total", CartDAO.calculateTotal(items));
        request.setAttribute("canCheckout", canCheckout);
        WebUtil.show(request, response, "cart");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        String action = ValidationUtil.clean(request.getParameter("action"));
        int productId = ValidationUtil.parseInt(request.getParameter("productId"), 0);
        int quantity = ValidationUtil.parseInt(request.getParameter("quantity"), 0);

        if (action.equals("remove")) {
            cartDAO.remove(user.getUserId(), productId);
            WebUtil.success(request, "Removed from your cart.");
        } else if (action.equals("add")) {
            // Adding again increases the quantity that is already in the cart
            int inCart = cartDAO.getQuantity(user.getUserId(), productId);
            saveQuantity(request, user, productId, quantity, inCart);
        } else if (action.equals("update")) {
            saveQuantity(request, user, productId, quantity, 0);
        }
        WebUtil.redirect(request, response, WebUtil.getReturnPath(request, "/cart"));
    }

    /** Checks the product, the quantity and the stock before saving. */
    private void saveQuantity(HttpServletRequest request, User user, int productId, int quantity, int inCart) {
        Product product = productDAO.findById(productId);
        if (product == null || !product.isActive()) {
            WebUtil.error(request, "This product is no longer available.");
        } else if (quantity < 1) {
            WebUtil.error(request, "Enter a quantity of 1 or more.");
        } else if (!product.isInStock()) {
            WebUtil.error(request, product.getProductName() + " is out of stock.");
        } else if (quantity > product.getStock() - inCart) {
            String message = "Only " + product.getStock() + " of " + product.getProductName() + " in stock.";
            if (inCart > 0) {
                message += " You already have " + inCart + " in your cart.";
            }
            WebUtil.error(request, message);
        } else {
            cartDAO.setQuantity(user.getUserId(), productId, inCart + quantity);
            WebUtil.success(request, inCart == 0 && "add".equals(request.getParameter("action"))
                    ? product.getProductName() + " added to your cart." : "Your cart is updated.");
        }
    }
}
