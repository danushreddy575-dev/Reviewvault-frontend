package com.productreview.microservice.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ReviewRequest {
    @NotNull
    private Long productId;
    @NotBlank
    @Size(min = 3, max = 200)
    private String title;
    @NotBlank
    @Size(min = 10, max = 2000)
    private String content;
    @NotNull
    @Min(1)
    @Max(5)
    private Integer rating;

    public ReviewRequest() {
    }

    public ReviewRequest(Long productId, String title, String content, Integer rating) {
        this.productId = productId;
        this.title = title;
        this.content = content;
        this.rating = rating;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }
}
