package com.glowcart.servlet;

import com.glowcart.dao.OrderDAO;
import com.glowcart.model.Order;
import com.glowcart.model.User;
import com.glowcart.util.OrderException;
import com.glowcart.util.ValidationUtil;
import com.glowcart.util.WebUtil;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Shows one order (also used as the order confirmation page) and lets the customer cancel it. */
@WebServlet("/order")
public class OrderDetailServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        Order order = orderDAO.findById(ValidationUtil.parseInt(request.getParameter("id"), 0));
        // Customers must not see the orders of other customers
        if (order == null || order.getUserId() != user.getUserId()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        request.setAttribute("order", order);
        request.setAttribute("steps", Order.STEPS);
        WebUtil.show(request, response, "order");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        int orderId = ValidationUtil.parseInt(request.getParameter("orderId"), 0);
        try {
            orderDAO.cancelByCustomer(orderId, user.getUserId());
            WebUtil.success(request, "Order #" + orderId + " is cancelled.");
        } catch (OrderException e) {
            WebUtil.error(request, e.getMessage());
        }
        WebUtil.redirect(request, response, "/order?id=" + orderId);
    }
}
