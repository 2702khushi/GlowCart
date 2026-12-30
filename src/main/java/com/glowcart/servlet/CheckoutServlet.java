package com.glowcart.servlet;

import com.glowcart.dao.CartDAO;
import com.glowcart.dao.CategoryDAO;
import com.glowcart.dao.OrderDAO;
import com.glowcart.model.CartItem;
import com.glowcart.model.Order;
import com.glowcart.model.User;
import com.glowcart.util.OrderException;
import com.glowcart.util.ValidationUtil;
import com.glowcart.util.WebUtil;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Shows the checkout form and places the order. */
@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final CartDAO cartDAO = new CartDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        showForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        String customerName = ValidationUtil.clean(request.getParameter("customerName"));
        String phone = ValidationUtil.clean(request.getParameter("phone"));
        // Line breaks are replaced so the address stays on one line
        String address = ValidationUtil.clean(request.getParameter("address")).replaceAll("\\s+", " ");
        String city = ValidationUtil.clean(request.getParameter("city"));
        String state = ValidationUtil.clean(request.getParameter("state"));
        String pincode = ValidationUtil.clean(request.getParameter("pincode"));

        Map<String, String> errors = new LinkedHashMap<>();
        if (!ValidationUtil.isValidName(customerName)) {
            errors.put("customerName", "Enter the name of the person receiving the order.");
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            errors.put("phone", "Enter a 10-digit mobile number starting with 6, 7, 8 or 9.");
        }
        if (!ValidationUtil.isLengthBetween(address, 10, 300)) {
            errors.put("address", "Enter the house number, street and area (10 to 300 characters).");
        }
        if (!ValidationUtil.isValidName(city)) {
            errors.put("city", "Enter your city.");
        }
        if (!ValidationUtil.isValidName(state) || state.length() > 50) {
            errors.put("state", "Enter your state.");
        }
        if (!ValidationUtil.isValidPincode(pincode)) {
            errors.put("pincode", "Enter a 6-digit PIN code.");
        }
        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            loadMenu(request, user);
            showForm(request, response);
            return;
        }

        Order order = new Order();
        order.setUserId(user.getUserId());
        order.setCustomerName(customerName);
        order.setPhone(phone);
        order.setDeliveryAddress(address + ", " + city + ", " + state + " " + pincode);
        try {
            BigDecimal shownTotal = ValidationUtil.parseAmount(request.getParameter("shownTotal"));
            int orderId = orderDAO.placeOrder(order, shownTotal);
            WebUtil.redirect(request, response, "/order?id=" + orderId + "&placed=true");
        } catch (OrderException e) {
            WebUtil.error(request, e.getMessage());
            WebUtil.redirect(request, response, "/cart");
        }
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        List<CartItem> items = cartDAO.findByUser(user.getUserId());
        boolean available = !items.isEmpty();
        for (CartItem item : items) {
            available = available && item.isAvailable();
        }
        if (!available) {
            WebUtil.error(request, items.isEmpty() ? "Your cart is empty. Add a product to check out."
                    : "Some products in your cart are not available. Update them to continue.");
            WebUtil.redirect(request, response, "/cart");
            return;
        }
        request.setAttribute("items", items);
        request.setAttribute("total", CartDAO.calculateTotal(items));
        WebUtil.show(request, response, "checkout");
    }

    /** The filter loads the menu only for GET requests, so load it here when the form has errors. */
    private void loadMenu(HttpServletRequest request, User user) {
        request.setAttribute("categories", new CategoryDAO().findAll());
        request.setAttribute("cartCount", cartDAO.countUnits(user.getUserId()));
    }
}
