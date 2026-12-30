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

/** Lists all products and activates or deactivates them. */
@WebServlet("/admin/products")
public class AdminProductServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String name = ValidationUtil.clean(request.getParameter("q"));
        request.setAttribute("q", name);
        request.setAttribute("products", productDAO.findForAdmin(name));
        WebUtil.show(request, response, "admin/products");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int productId = ValidationUtil.parseInt(request.getParameter("productId"), 0);
        String action = ValidationUtil.clean(request.getParameter("action"));
        Product product = productDAO.findById(productId);
        if (product == null) {
            WebUtil.error(request, "This product was not found.");
        } else if (action.equals("deactivate")) {
            productDAO.setActive(productId, false);
            WebUtil.success(request, product.getProductName() + " is hidden from the shop.");
        } else if (action.equals("activate")) {
            productDAO.setActive(productId, true);
            WebUtil.success(request, product.getProductName() + " is back in the shop.");
        }
        WebUtil.redirect(request, response, "/admin/products");
    }
}
