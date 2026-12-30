package com.glowcart.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.UUID;
import javax.servlet.http.Part;

/**
 * Saves the images uploaded by the admin.
 *
 * Uploaded files go to a "glowcart-uploads" folder in the home folder of the user running
 * Tomcat, not inside the web application. This way they are not lost when the project is
 * built or deployed again. Images that come with the project stay in webapp/images.
 */
public class ImageUtil {

    private static final String UPLOAD_PREFIX = "upload-";
    private static final long MAX_SIZE = 2 * 1024 * 1024; // 2 MB

    private ImageUtil() {
    }

    public static Path getUploadFolder() {
        return Paths.get(System.getProperty("user.home"), "glowcart-uploads");
    }

    /** Returns the web path of an image. The folder is "products" or "categories". */
    public static String getImageUrl(String folder, String fileName) {
        if (fileName != null && fileName.startsWith(UPLOAD_PREFIX)) {
            return "/uploads/" + fileName;
        }
        // The database stores the original picture names, which end in .svg. The pictures are now
        // photographs with the same names in .jpg format, so an existing database works unchanged.
        String photo = fileName == null ? "default.jpg" : fileName.replace(".svg", ".jpg");
        return "/images/" + folder + "/" + photo;
    }

    /** True if the admin chose a file in the form. */
    public static boolean hasFile(Part part) {
        return part != null && part.getSize() > 0;
    }

    /** Returns an error message, or null if the file is an acceptable image. */
    public static String checkImage(Part part) throws IOException {
        if (part.getSize() > MAX_SIZE) {
            return "The image must be 2 MB or smaller.";
        }
        if (findExtension(part) == null) {
            return "Choose a JPG, PNG or WebP image.";
        }
        return null;
    }

    /** Saves the file under a new random name and returns that name. */
    public static String saveImage(Part part) throws IOException {
        String fileName = UPLOAD_PREFIX + UUID.randomUUID() + findExtension(part);
        Files.createDirectories(getUploadFolder());
        try (InputStream input = part.getInputStream()) {
            Files.copy(input, getUploadFolder().resolve(fileName));
        }
        return fileName;
    }

    /** Checks the first bytes of the file, because a file name can lie about its type. */
    private static String findExtension(Part part) throws IOException {
        byte[] start;
        try (InputStream input = part.getInputStream()) {
            start = input.readNBytes(12);
        }
        if (start.length < 12) {
            return null;
        }
        if ((start[0] & 0xFF) == 0xFF && (start[1] & 0xFF) == 0xD8 && (start[2] & 0xFF) == 0xFF) {
            return ".jpg";
        }
        if ((start[0] & 0xFF) == 0x89 && start[1] == 'P' && start[2] == 'N' && start[3] == 'G') {
            return ".png";
        }
        String type = new String(Arrays.copyOfRange(start, 0, 4)) + new String(Arrays.copyOfRange(start, 8, 12));
        return type.equals("RIFFWEBP") ? ".webp" : null;
    }
}
