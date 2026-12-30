package com.glowcart.util;

/**
 * Thrown by the DAO classes when a database operation fails.
 * web.xml sends this exception to a friendly error page.
 */
public class DatabaseException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
