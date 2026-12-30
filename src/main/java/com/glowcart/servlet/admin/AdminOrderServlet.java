package com.glowcart.servlet.admin;

import com.glowcart.dao.OrderDAO;
import com.glowcart.util.ValidationUtil;
import com.glowcart.util.WebUtil;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Lists customer orders, with a filter by status. */
@WebServlet("/admin/orders")
public class AdminOrderServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final List<String> STATUSES =
            Arrays.asList("Pending", "Confirmed", "Shipped", "Delivered", "Cancelled");

    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String status = ValidationUtil.clean(request.getParameter("status"));
        if (!STATUSES.contains(status)) {
            status = "";
        }
        request.setAttribute("status", status);
        request.setAttribute("statuses", STATUSES);
        request.setAttribute("orders", orderDAO.findByStatus(status));
        WebUtil.show(request, response, "admin/orders");
    }
}
