package com.glowcart.servlet;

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

/** Shop page: search, category filter, skin-type filter, sorting and page numbers. */
@WebServlet("/products")
public class ProductListServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final int PAGE_SIZE = 12;

    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String name = ValidationUtil.clean(request.getParameter("q"));
        if (name.length() > 100) {
            name = name.substring(0, 100);
        }
        int categoryId = ValidationUtil.parseInt(request.getParameter("category"), 0);
        String skinType = ValidationUtil.clean(request.getParameter("skin"));
        if (!Product.SKIN_TYPES.contains(skinType)) {
            skinType = ""; // ignore unknown values
        }
        String sort = ValidationUtil.clean(request.getParameter("sort"));

        // Work out how many pages there are and keep the page number inside that range
        int totalProducts = productDAO.countSearch(name, categoryId, skinType);
        int totalPages = Math.max(1, (totalProducts + PAGE_SIZE - 1) / PAGE_SIZE);
        int page = ValidationUtil.parseInt(request.getParameter("page"), 1);
        page = Math.max(1, Math.min(page, totalPages));

        request.setAttribute("products", productDAO.search(name, categoryId, skinType, sort, page, PAGE_SIZE));
        request.setAttribute("totalProducts", totalProducts);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("currentPage", page);
        request.setAttribute("q", name);
        request.setAttribute("categoryId", categoryId);
        request.setAttribute("skin", skinType);
        request.setAttribute("sort", sort);
        request.setAttribute("skinTypes", Product.SKIN_TYPES);
        WebUtil.show(request, response, "products");
    }
}
