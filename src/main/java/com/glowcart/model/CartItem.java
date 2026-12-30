package com.glowcart.model;

import java.math.BigDecimal;

/** One product in a cart, with its quantity. */
public class CartItem {

    private Product product;
    private int quantity;

    public BigDecimal getSubtotal() {
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    /** False if the product was removed from the shop or there is not enough stock. */
    public boolean isAvailable() {
        return product.isActive() && product.getStock() >= quantity;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
