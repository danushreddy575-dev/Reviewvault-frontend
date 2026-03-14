package com.productreview.microservice.service;

import com.productreview.microservice.dto.ProductRequest;
import com.productreview.microservice.dto.ProductResponse;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProductService {
    private final List<ProductResponse> products = new ArrayList<>(List.of(
            new ProductResponse(1L, "Wireless Noise-Cancelling Headphones", "Audio", "\uD83C\uDFA7", "$299",
                    "Premium over-ear headphones with adaptive noise cancellation and 30-hour battery life."),
            new ProductResponse(2L, "Smart Home Hub Pro", "Smart Home", "\uD83C\uDFE0", "$149",
                    "Centralize lighting, security, and automations with a voice-enabled smart home hub."),
            new ProductResponse(3L, "Ergonomic Standing Desk Mat", "Office", "\uD83D\uDDA5\uFE0F", "$89",
                    "Supportive anti-fatigue mat designed for long standing sessions at adjustable desks."),
            new ProductResponse(4L, "Portable Espresso Maker", "Kitchen", "\u2615", "$119",
                    "Compact manual espresso maker built for travel, camping, and small-space kitchens."),
            new ProductResponse(5L, "Fitness Smartwatch X", "Wearables", "\u2328", "$199",
                    "Track workouts, sleep, and heart rate with a lightweight all-day smartwatch."),
            new ProductResponse(6L, "4K UltraWide Monitor", "Office", "\uD83D\uDDA5", "$449",
                    "High-resolution ultrawide monitor built for productivity, design, and streaming."),
            new ProductResponse(7L, "Air Purifier Max", "Home", "\uD83C\uDF2C", "$229",
                    "Quiet room purifier with HEPA filtration for smoke, pollen, and dust reduction."),
            new ProductResponse(8L, "Mechanical Keyboard Pro", "Accessories", "\u2328\uFE0F", "$139",
                    "Tactile wireless keyboard with hot-swappable switches and compact layout.")
    ));

    private final AtomicLong nextId = new AtomicLong(9L);

    public synchronized List<ProductResponse> getAllProducts() {
        return products.stream()
                .sorted(Comparator.comparing(ProductResponse::getId))
                .toList();
    }

    public synchronized ProductResponse getProduct(Long id) {
        return products.stream()
                .filter(product -> product.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + id));
    }

    public synchronized ProductResponse createProduct(ProductRequest request) {
        ProductResponse product = new ProductResponse(
                nextId.getAndIncrement(),
                request.getName(),
                request.getCategory(),
                request.getEmoji(),
                request.getPrice(),
                request.getDescription()
        );
        products.add(product);
        return product;
    }
}
