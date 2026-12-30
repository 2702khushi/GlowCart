package com.glowcart.servlet.admin;

import com.glowcart.dao.AdminDAO;
import com.glowcart.model.Admin;
import com.glowcart.util.PasswordUtil;
import com.glowcart.util.ValidationUtil;
import com.glowcart.util.WebUtil;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Logs an administrator in. Admins are separate from customers. */
@WebServlet("/admin/login")
public class AdminLoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final AdminDAO adminDAO = new AdminDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getSession().getAttribute("admin") != null) {
            WebUtil.redirect(request, response, "/admin/dashboard");
            return;
        }
        WebUtil.show(request, response, "admin/login");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = ValidationUtil.clean(request.getParameter("username"));
        String password = request.getParameter("password");
        Admin admin = username.isEmpty() ? null : adminDAO.findByUsername(username);
        if (admin == null || password == null || !PasswordUtil.checkPassword(password, admin.getPasswordHash())) {
            request.setAttribute("loginError", "The username or password is incorrect.");
            WebUtil.show(request, response, "admin/login");
            return;
        }
        request.changeSessionId();
        admin.setPasswordHash(null);
        request.getSession().setAttribute("admin", admin);
        WebUtil.redirect(request, response, "/admin/dashboard");
    }
}
