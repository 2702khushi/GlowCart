package com.glowcart.servlet;

import com.glowcart.dao.OrderDAO;
import com.glowcart.model.User;
import com.glowcart.util.WebUtil;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Shows the orders of the logged-in customer. */
@WebServlet("/orders")
public class OrderListServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        request.setAttribute("orders", orderDAO.findByUser(user.getUserId()));
        WebUtil.show(request, response, "orders");
    }
}
