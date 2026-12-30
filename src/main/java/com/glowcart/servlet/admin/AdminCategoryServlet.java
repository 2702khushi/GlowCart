package com.glowcart.servlet.admin;

import com.glowcart.dao.CategoryDAO;
import com.glowcart.model.Category;
import com.glowcart.util.ImageUtil;
import com.glowcart.util.ValidationUtil;
import com.glowcart.util.WebUtil;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

/** Lists, adds, edits and deletes product categories. */
@WebServlet("/admin/categories")
@MultipartConfig(maxFileSize = 20 * 1024 * 1024) // ImageUtil applies the real limit of 2 MB
public class AdminCategoryServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final CategoryDAO categoryDAO = new CategoryDAO();

    /** The page shows the list and one form. With ?edit=id the form is filled with that category. */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Category category = categoryDAO.findById(ValidationUtil.parseInt(request.getParameter("edit"), 0));
        showPage(request, response, category == null ? new Category() : category);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = ValidationUtil.clean(request.getParameter("action"));
        int categoryId = ValidationUtil.parseInt(request.getParameter("categoryId"), 0);
        if (action.equals("delete")) {
            if (categoryDAO.delete(categoryId)) {
                WebUtil.success(request, "The category is deleted.");
            } else {
                WebUtil.error(request, "This category cannot be deleted because it still has products.");
            }
            WebUtil.redirect(request, response, "/admin/categories");
        } else {
            save(request, response, categoryId);
        }
    }

    private void save(HttpServletRequest request, HttpServletResponse response, int categoryId)
            throws ServletException, IOException {
        Category category = new Category();
        if (categoryId > 0) {
            category = categoryDAO.findById(categoryId);
            if (category == null) {
                WebUtil.error(request, "This category was not found.");
                WebUtil.redirect(request, response, "/admin/categories");
                return;
            }
        }
        category.setCategoryName(ValidationUtil.clean(request.getParameter("categoryName")));
        category.setDescription(ValidationUtil.clean(request.getParameter("description")));

        Map<String, String> errors = new LinkedHashMap<>();
        if (!ValidationUtil.isLengthBetween(category.getCategoryName(), 2, 50)) {
            errors.put("categoryName", "Enter a name of 2 to 50 characters.");
        }
        if (!ValidationUtil.isLengthBetween(category.getDescription(), 5, 255)) {
            errors.put("description", "Enter a description of 5 to 255 characters.");
        }
        Part imageFile = request.getPart("imageFile");
        if (ImageUtil.hasFile(imageFile)) {
            String imageError = ImageUtil.checkImage(imageFile);
            if (imageError != null) {
                errors.put("imageFile", imageError);
            }
        }

        if (errors.isEmpty()) {
            if (ImageUtil.hasFile(imageFile)) {
                category.setImage(ImageUtil.saveImage(imageFile));
            } else if (category.getImage() == null) {
                category.setImage("default.svg");
            }
            boolean saved = categoryId > 0 ? categoryDAO.update(category) : categoryDAO.insert(category);
            if (saved) {
                WebUtil.success(request, category.getCategoryName() + " is saved.");
                WebUtil.redirect(request, response, "/admin/categories");
                return;
            }
            errors.put("categoryName", "Another category already has this name.");
        }
        request.setAttribute("errors", errors);
        showPage(request, response, category);
    }

    private void showPage(HttpServletRequest request, HttpServletResponse response, Category category)
            throws ServletException, IOException {
        request.setAttribute("category", category);
        request.setAttribute("categories", categoryDAO.findAll());
        WebUtil.show(request, response, "admin/categories");
    }
}
