package com.glowcart.model;

import com.glowcart.util.ImageUtil;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** A cosmetics product. */
public class Product {

    /** The four skin types customers can filter by. */
    public static final List<String> SKIN_TYPES = Arrays.asList("Normal", "Oily", "Dry", "Combination");

    private int productId;
    private int categoryId;
    private String categoryName;
    private String productName;
    private String description;
    private BigDecimal price;
    private int stock;
    private int lowStockLimit;
    private String image;
    private String ingredients;
    private String keyIngredients;
    private BigDecimal rating;
    private int ratingCount;
    private boolean featured;
    private boolean active;
    private List<String> skinTypes = new ArrayList<>();
    private int unitsSold;

    public String getImageUrl() {
        return ImageUtil.getImageUrl("products", image);
    }

    public boolean isInStock() {
        return stock > 0;
    }

    public boolean isLowStock() {
        return stock <= lowStockLimit;
    }

    /** Splits the key ingredients text (one "Name: purpose" on each line) into a list. */
    public List<Ingredient> getKeyIngredientList() {
        List<Ingredient> list = new ArrayList<>();
        for (String line : keyIngredients.split("\\R")) {
            String[] parts = line.split(":", 2);
            if (parts.length == 2) {
                list.add(new Ingredient(parts[0].trim(), parts[1].trim()));
            }
        }
        return list;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getLowStockLimit() {
        return lowStockLimit;
    }

    public void setLowStockLimit(int lowStockLimit) {
        this.lowStockLimit = lowStockLimit;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getIngredients() {
        return ingredients;
    }

    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }

    public String getKeyIngredients() {
        return keyIngredients;
    }

    public void setKeyIngredients(String keyIngredients) {
        this.keyIngredients = keyIngredients;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

    public int getRatingCount() {
        return ratingCount;
    }

    public void setRatingCount(int ratingCount) {
        this.ratingCount = ratingCount;
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public List<String> getSkinTypes() {
        return skinTypes;
    }

    public void setSkinTypes(List<String> skinTypes) {
        this.skinTypes = skinTypes;
    }

    public int getUnitsSold() {
        return unitsSold;
    }

    public void setUnitsSold(int unitsSold) {
        this.unitsSold = unitsSold;
    }
}
