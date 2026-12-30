package com.glowcart.servlet.admin;

import com.glowcart.dao.ProductDAO;
import com.glowcart.model.Product;
import com.glowcart.util.ValidationUtil;
import com.glowcart.util.WebUtil;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Shows the stock of every active product and updates it. */
@WebServlet("/admin/stock")
public class AdminStockServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        boolean onlyLowStock = "low".equals(request.getParameter("show"));
        request.setAttribute("onlyLowStock", onlyLowStock);
        request.setAttribute("products", productDAO.findForStockPage(onlyLowStock));
        WebUtil.show(request, response, "admin/stock");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Product product = productDAO.findById(ValidationUtil.parseInt(request.getParameter("productId"), 0));
        int oldStock = ValidationUtil.parseInt(request.getParameter("oldStock"), -1);
        int newStock = ValidationUtil.parseInt(request.getParameter("newStock"), -1);
        if (product == null) {
            WebUtil.error(request, "This product was not found.");
        } else if (newStock < 0 || newStock > 10000) {
            WebUtil.error(request, "Enter a stock quantity from 0 to 10000.");
        } else if (productDAO.updateStock(product.getProductId(), oldStock, newStock)) {
            WebUtil.success(request, product.getProductName() + " now has " + newStock + " in stock.");
        } else {
            WebUtil.error(request, "The stock of " + product.getProductName()
                    + " changed while this page was open. Check the new number and try again.");
        }
        WebUtil.redirect(request, response, "/admin/stock"
                + ("low".equals(request.getParameter("show")) ? "?show=low" : ""));
    }
}
