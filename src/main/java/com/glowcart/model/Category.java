package com.glowcart.model;

import com.glowcart.util.ImageUtil;

/** A product category such as Skincare. */
public class Category {

    private int categoryId;
    private String categoryName;
    private String description;
    private String image;
    private int productCount;

    public String getImageUrl() {
        return ImageUtil.getImageUrl("categories", image);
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public int getProductCount() {
        return productCount;
    }

    public void setProductCount(int productCount) {
        this.productCount = productCount;
    }
}
