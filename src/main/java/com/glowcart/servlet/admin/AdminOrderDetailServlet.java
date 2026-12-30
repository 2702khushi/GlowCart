package com.glowcart.servlet.admin;

import com.glowcart.dao.OrderDAO;
import com.glowcart.model.Order;
import com.glowcart.util.OrderException;
import com.glowcart.util.ValidationUtil;
import com.glowcart.util.WebUtil;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Shows one customer order and updates its status. */
@WebServlet("/admin/order")
public class AdminOrderDetailServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Order order = orderDAO.findById(ValidationUtil.parseInt(request.getParameter("id"), 0));
        if (order == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        request.setAttribute("order", order);
        request.setAttribute("steps", Order.STEPS);
        WebUtil.show(request, response, "admin/order");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int orderId = ValidationUtil.parseInt(request.getParameter("orderId"), 0);
        String status = ValidationUtil.clean(request.getParameter("status"));
        try {
            orderDAO.updateStatus(orderId, status);
            WebUtil.success(request, "Order #" + orderId + " is now " + status.toLowerCase() + "."
                    + (status.equals("Cancelled") ? " Its products are back in stock." : ""));
        } catch (OrderException e) {
            WebUtil.error(request, e.getMessage());
            if (orderDAO.findById(orderId) == null) {
                WebUtil.redirect(request, response, "/admin/orders");
                return;
            }
        }
        WebUtil.redirect(request, response, "/admin/order?id=" + orderId);
    }
}
