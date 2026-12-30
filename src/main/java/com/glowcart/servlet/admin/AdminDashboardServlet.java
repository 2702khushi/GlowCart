package com.glowcart.servlet.admin;

import com.glowcart.dao.DashboardDAO;
import com.glowcart.dao.OrderDAO;
import com.glowcart.dao.ProductDAO;
import com.glowcart.util.WebUtil;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Shows live store figures, charts and low-stock alerts. */
@WebServlet({"/admin", "/admin/dashboard"})
public class AdminDashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final DashboardDAO dashboardDAO = new DashboardDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("stats", dashboardDAO.findStats());
        request.setAttribute("salesByDay", dashboardDAO.findSalesByDay());
        request.setAttribute("ordersByStatus", dashboardDAO.findOrdersByStatus());
        request.setAttribute("lowStock", productDAO.findForStockPage(true));
        request.setAttribute("bestSellers", productDAO.findBestSellers(5));
        request.setAttribute("recentOrders", orderDAO.findRecent(5));
        WebUtil.show(request, response, "admin/dashboard");
    }
}
