package com.productreview.microservice.dto;

import jakarta.validation.constraints.NotBlank;

public class ProductRequest {
    @NotBlank
    private String name;
    @NotBlank
    private String category;
    @NotBlank
    private String emoji;
    @NotBlank
    private String price;
    @NotBlank
    private String description;

    public ProductRequest() {
    }

    public ProductRequest(String name, String category, String emoji, String price, String description) {
        this.name = name;
        this.category = category;
        this.emoji = emoji;
        this.price = price;
        this.description = description;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getEmoji() { return emoji; }
    public void setEmoji(String emoji) { this.emoji = emoji; }
    public String getPrice() { return price; }
    public void setPrice(String price) { this.price = price; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
