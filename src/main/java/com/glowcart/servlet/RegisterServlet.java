package com.glowcart.servlet;

import com.glowcart.dao.CategoryDAO;
import com.glowcart.dao.UserDAO;
import com.glowcart.model.User;
import com.glowcart.util.PasswordUtil;
import com.glowcart.util.ValidationUtil;
import com.glowcart.util.WebUtil;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Creates a new customer account. */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getSession().getAttribute("user") != null) {
            WebUtil.redirect(request, response, "/home");
            return;
        }
        WebUtil.show(request, response, "register");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String fullName = ValidationUtil.clean(request.getParameter("fullName"));
        String email = ValidationUtil.clean(request.getParameter("email")).toLowerCase();
        String phone = ValidationUtil.clean(request.getParameter("phone"));
        String password = request.getParameter("password") == null ? "" : request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        // Field name -> error message. The JSP shows each message under its field.
        Map<String, String> errors = new LinkedHashMap<>();
        if (!ValidationUtil.isValidName(fullName)) {
            errors.put("fullName", "Enter your full name using letters only.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            errors.put("email", "Enter a valid email address, such as name@example.com.");
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            errors.put("phone", "Enter a 10-digit mobile number starting with 6, 7, 8 or 9.");
        }
        if (!ValidationUtil.isValidPassword(password)) {
            errors.put("password", "Use 8 to 64 characters with at least one letter and one number.");
        } else if (!password.equals(confirmPassword)) {
            errors.put("confirmPassword", "The two passwords do not match.");
        }

        if (errors.isEmpty()) {
            User user = new User();
            user.setFullName(fullName);
            user.setEmail(email);
            user.setPhone(phone);
            user.setPasswordHash(PasswordUtil.hashPassword(password));
            if (userDAO.insert(user)) {
                WebUtil.success(request, "Your account is ready. Log in to start shopping.");
                WebUtil.redirect(request, response, "/login");
                return;
            }
            errors.put("email", "This email is already registered. Log in instead.");
        }

        request.setAttribute("errors", errors);
        // The filter loads the menu only for GET requests, so load it here for the form
        request.setAttribute("categories", new CategoryDAO().findAll());
        WebUtil.show(request, response, "register");
    }
}
