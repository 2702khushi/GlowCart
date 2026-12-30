package com.glowcart.model;

/** One important ingredient and its commonly stated cosmetic purpose. */
public class Ingredient {

    private String name;
    private String purpose;

    public Ingredient(String name, String purpose) {
        this.name = name;
        this.purpose = purpose;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }
}
