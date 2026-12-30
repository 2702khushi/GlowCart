package com.glowcart.servlet;

import com.glowcart.dao.ProductDAO;
import com.glowcart.model.Product;
import com.glowcart.util.WebUtil;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Shows the home page. */
@WebServlet("/home")
public class HomeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final int PRODUCTS_PER_SECTION = 4;

    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Product> featured = productDAO.findFeatured(PRODUCTS_PER_SECTION);
        request.setAttribute("bestSellers", productDAO.findBestSellers(PRODUCTS_PER_SECTION));
        request.setAttribute("newArrivals", productDAO.findNewArrivals(PRODUCTS_PER_SECTION));
        request.setAttribute("featured", featured);
        if (!featured.isEmpty()) {
            request.setAttribute("spotlight", featured.get(0)); // used in the ingredients section
        }
        WebUtil.show(request, response, "home");
    }
}
