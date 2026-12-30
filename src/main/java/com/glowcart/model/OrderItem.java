package com.glowcart.model;

import com.glowcart.util.ImageUtil;
import java.math.BigDecimal;

/** One product line inside an order. Name and price are copies from the order date. */
public class OrderItem {

    private int productId;
    private String productName;
    private BigDecimal price;
    private int quantity;
    private String image;
    private boolean productActive;

    public BigDecimal getSubtotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }

    public String getImageUrl() {
        return ImageUtil.getImageUrl("products", image);
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public boolean isProductActive() {
        return productActive;
    }

    public void setProductActive(boolean productActive) {
        this.productActive = productActive;
    }
}
