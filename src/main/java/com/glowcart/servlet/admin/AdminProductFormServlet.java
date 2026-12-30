package com.glowcart.servlet.admin;

import com.glowcart.dao.CategoryDAO;
import com.glowcart.dao.ProductDAO;
import com.glowcart.model.Product;
import com.glowcart.util.ImageUtil;
import com.glowcart.util.ValidationUtil;
import com.glowcart.util.WebUtil;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

/** Adds a new product or edits an existing one (when the URL has an id). */
@WebServlet("/admin/product-form")
@MultipartConfig(maxFileSize = 20 * 1024 * 1024) // ImageUtil applies the real limit of 2 MB
public class AdminProductFormServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int productId = ValidationUtil.parseInt(request.getParameter("id"), 0);
        Product product = new Product();
        product.setLowStockLimit(10); // suggested value for a new product
        if (productId > 0) {
            product = productDAO.findById(productId);
            if (product == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        }
        showForm(request, response, product);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int productId = ValidationUtil.parseInt(request.getParameter("id"), 0);
        Product product = new Product();
        if (productId > 0) {
            product = productDAO.findById(productId);
            if (product == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        }

        Map<String, String> errors = readForm(request, product);
        Part imageFile = request.getPart("imageFile");
        if (ImageUtil.hasFile(imageFile)) {
            String imageError = ImageUtil.checkImage(imageFile);
            if (imageError != null) {
                errors.put("imageFile", imageError);
            }
        }
        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            showForm(request, response, product);
            return;
        }

        if (ImageUtil.hasFile(imageFile)) {
            product.setImage(ImageUtil.saveImage(imageFile));
        } else if (product.getImage() == null) {
            product.setImage("default.svg"); // new product without a picture
        }
        if (productId > 0) {
            productDAO.update(product);
            WebUtil.success(request, product.getProductName() + " is updated.");
        } else {
            productDAO.insert(product);
            WebUtil.success(request, product.getProductName() + " is added to the shop.");
        }
        WebUtil.redirect(request, response, "/admin/products");
    }

    /** Copies the form values into the product and returns the errors (field name -> message). */
    private Map<String, String> readForm(HttpServletRequest request, Product product) {
        Map<String, String> errors = new LinkedHashMap<>();

        product.setProductName(ValidationUtil.clean(request.getParameter("productName")));
        if (!ValidationUtil.isLengthBetween(product.getProductName(), 3, 100)) {
            errors.put("productName", "Enter a name of 3 to 100 characters.");
        }

        product.setCategoryId(ValidationUtil.parseInt(request.getParameter("categoryId"), 0));
        if (categoryDAO.findById(product.getCategoryId()) == null) {
            errors.put("categoryId", "Choose a category.");
        }

        product.setPrice(ValidationUtil.parsePrice(request.getParameter("price")));
        if (product.getPrice() == null) {
            errors.put("price", "Enter a price from 1 to 100000, with up to 2 decimals.");
        }

        product.setLowStockLimit(ValidationUtil.parseInt(request.getParameter("lowStockLimit"), -1));
        if (product.getLowStockLimit() < 0 || product.getLowStockLimit() > 10000) {
            errors.put("lowStockLimit", "Enter a whole number from 0 to 10000.");
        }

        if (product.getProductId() == 0) { // stock is part of the form only for a new product
            product.setStock(ValidationUtil.parseInt(request.getParameter("stock"), -1));
            if (product.getStock() < 0 || product.getStock() > 10000) {
                errors.put("stock", "Enter a whole number from 0 to 10000.");
            }
        }

        product.setDescription(ValidationUtil.clean(request.getParameter("description")));
        if (!ValidationUtil.isLengthBetween(product.getDescription(), 10, 1000)) {
            errors.put("description", "Enter a description of 10 to 1000 characters.");
        }

        product.setIngredients(ValidationUtil.clean(request.getParameter("ingredients")));
        if (!ValidationUtil.isLengthBetween(product.getIngredients(), 3, 2000)) {
            errors.put("ingredients", "Enter the full ingredient list, separated by commas.");
        }

        product.setKeyIngredients(ValidationUtil.clean(request.getParameter("keyIngredients")));
        for (String line : product.getKeyIngredients().split("\\R")) {
            if (!line.matches("[^:]*[^:\\s][^:]*:.*\\S.*") || product.getKeyIngredients().length() > 2000) {
                errors.put("keyIngredients", "Write one ingredient on each line, like this: Glycerin: attracts water");
            }
        }

        List<String> skinTypes = new ArrayList<>();
        String[] selected = request.getParameterValues("skinTypes");
        if (selected != null) {
            for (String skinType : Product.SKIN_TYPES) {
                if (Arrays.asList(selected).contains(skinType)) {
                    skinTypes.add(skinType);
                }
            }
        }
        product.setSkinTypes(skinTypes);
        if (skinTypes.isEmpty()) {
            errors.put("skinTypes", "Choose at least one skin type.");
        }

        product.setFeatured(request.getParameter("featured") != null);
        return errors;
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, Product product)
            throws ServletException, IOException {
        request.setAttribute("product", product);
        request.setAttribute("categories", categoryDAO.findAll());
        request.setAttribute("allSkinTypes", Product.SKIN_TYPES);
        WebUtil.show(request, response, "admin/product-form");
    }
}
