package com.glowcart.util;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Small helper methods shared by the servlets. */
public class WebUtil {

    private WebUtil() {
    }

    /** Opens a JSP page from WEB-INF/views, for example "cart" or "admin/orders". */
    public static void show(HttpServletRequest request, HttpServletResponse response, String page)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/" + page + ".jsp").forward(request, response);
    }

    /** Redirects to a path inside this application. */
    public static void redirect(HttpServletRequest request, HttpServletResponse response, String path)
            throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }

    /** Saves a message that is shown once on the next page. */
    public static void success(HttpServletRequest request, String message) {
        request.getSession().setAttribute("successMessage", message);
    }

    public static void error(HttpServletRequest request, String message) {
        request.getSession().setAttribute("errorMessage", message);
    }

    /**
     * Reads the hidden "returnTo" field, so an action can go back to the page it came from.
     * Only paths inside this website are accepted.
     */
    public static String getReturnPath(HttpServletRequest request, String defaultPath) {
        String path = ValidationUtil.clean(request.getParameter("returnTo"));
        boolean safe = path.startsWith("/") && !path.startsWith("//")
                && !path.contains("\\") && !path.contains("\r") && !path.contains("\n");
        return safe ? path : defaultPath;
    }
}
