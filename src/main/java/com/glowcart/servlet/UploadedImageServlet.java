package com.glowcart.servlet;

import com.glowcart.util.ImageUtil;
import com.glowcart.util.WebUtil;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Sends images that the admin uploaded. See ImageUtil for the folder. */
@WebServlet("/uploads/*")
public class UploadedImageServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String fileName = request.getPathInfo() == null ? "" : request.getPathInfo().substring(1);
        // Accept only the names created by ImageUtil, so no other file can be read
        if (!fileName.matches("upload-[0-9a-f-]{36}\\.(jpg|png|webp)")) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        Path file = ImageUtil.getUploadFolder().resolve(fileName);
        if (!Files.exists(file)) {
            // The file was deleted from the folder: show a neutral picture, not a broken image
            WebUtil.redirect(request, response, "/images/products/default.jpg");
            return;
        }
        String extension = fileName.substring(fileName.lastIndexOf('.') + 1);
        response.setContentType("image/" + (extension.equals("jpg") ? "jpeg" : extension));
        response.setContentLengthLong(Files.size(file));
        Files.copy(file, response.getOutputStream());
    }
}
