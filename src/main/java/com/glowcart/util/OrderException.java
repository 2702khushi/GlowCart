package com.glowcart.util;

/** Thrown when an order cannot be placed or changed. The message is shown to the user. */
public class OrderException extends Exception {

    private static final long serialVersionUID = 1L;

    public OrderException(String message) {
        super(message);
    }
}
