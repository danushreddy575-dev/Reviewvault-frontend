package com.productreview.microservice.dto;

public class ProductResponse {
    private Long id;
    private String name;
    private String category;
    private String emoji;
    private String price;
    private String description;

    public ProductResponse() {
    }

    public ProductResponse(Long id, String name, String category, String emoji, String price, String description) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.emoji = emoji;
        this.price = price;
        this.description = description;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
