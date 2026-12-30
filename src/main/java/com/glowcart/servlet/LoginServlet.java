package com.glowcart.servlet;

import com.glowcart.dao.CategoryDAO;
import com.glowcart.dao.UserDAO;
import com.glowcart.model.User;
import com.glowcart.util.PasswordUtil;
import com.glowcart.util.ValidationUtil;
import com.glowcart.util.WebUtil;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/** Logs a customer in and stores the customer in the session. */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getSession().getAttribute("user") != null) {
            WebUtil.redirect(request, response, "/home");
            return;
        }
        WebUtil.show(request, response, "login");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = ValidationUtil.clean(request.getParameter("email")).toLowerCase();
        String password = request.getParameter("password");

        User user = email.isEmpty() ? null : userDAO.findByEmail(email);
        if (user == null || password == null || !PasswordUtil.checkPassword(password, user.getPasswordHash())) {
            // The same message for both cases, so nobody can test which emails are registered
            request.setAttribute("loginError", "The email or password is incorrect.");
            request.setAttribute("categories", new CategoryDAO().findAll());
            WebUtil.show(request, response, "login");
            return;
        }

        request.changeSessionId(); // a new session id after login prevents session fixation
        HttpSession session = request.getSession();
        user.setPasswordHash(null); // not needed any more, so do not keep it in the session
        session.setAttribute("user", user);

        // Continue to the page that asked for the login, if there was one
        String path = (String) session.getAttribute("pathAfterLogin");
        session.removeAttribute("pathAfterLogin");
        WebUtil.success(request, "Welcome, " + user.getFirstName() + ".");
        WebUtil.redirect(request, response, path == null ? "/home" : path);
    }
}
