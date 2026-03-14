package com.productreview.microservice.controller;

import com.productreview.microservice.dto.ProductRequest;
import com.productreview.microservice.dto.ProductResponse;
import com.productreview.microservice.dto.ReviewResponse;
import com.productreview.microservice.dto.UserResponse;
import com.productreview.microservice.enums.ReviewStatus;
import com.productreview.microservice.repository.ReviewRepository;
import com.productreview.microservice.service.ProductService;
import com.productreview.microservice.service.ReviewService;
import com.productreview.microservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final ReviewService reviewSvc;
    private final UserService userSvc;
    private final ReviewRepository reviewRepo;
    private final ProductService productService;

    public AdminController(ReviewService reviewSvc, UserService userSvc, ReviewRepository reviewRepo, ProductService productService) {
        this.reviewSvc = reviewSvc;
        this.userSvc = userSvc;
        this.reviewRepo = reviewRepo;
        this.productService = productService;
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> stats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalUsers", userSvc.getAll().size());
        stats.put("totalReviews", reviewRepo.count());
        stats.put("pendingReviews", reviewRepo.countByStatus(ReviewStatus.PENDING));
        stats.put("approvedReviews", reviewRepo.countByStatus(ReviewStatus.APPROVED));
        stats.put("rejectedReviews", reviewRepo.countByStatus(ReviewStatus.REJECTED));
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> users() {
        return ResponseEntity.ok(userSvc.getAll());
    }

    @GetMapping("/products")
    public ResponseEntity<List<ProductResponse>> products() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @PostMapping("/products")
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(productService.createProduct(request));
    }

    @PatchMapping("/users/{id}/toggle")
    public ResponseEntity<UserResponse> toggle(@PathVariable Long id) {
        return ResponseEntity.ok(userSvc.toggleEnabled(id));
    }

    @PatchMapping("/users/{id}/role")
    public ResponseEntity<UserResponse> role(@PathVariable Long id, @RequestParam String role) {
        return ResponseEntity.ok(userSvc.changeRole(id, role));
    }

    @GetMapping("/reviews")
    public ResponseEntity<List<ReviewResponse>> reviews() {
        return ResponseEntity.ok(reviewSvc.getAllReviews());
    }

    @GetMapping("/reviews/status/{status}")
    public ResponseEntity<List<ReviewResponse>> byStatus(@PathVariable String status) {
        try {
            return ResponseEntity.ok(reviewSvc.getByStatus(ReviewStatus.valueOf(status.toUpperCase())));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid review status: " + status);
        }
    }

    @PatchMapping("/reviews/{id}/approve")
    public ResponseEntity<ReviewResponse> approve(@PathVariable Long id) {
        return ResponseEntity.ok(reviewSvc.setStatus(id, ReviewStatus.APPROVED));
    }

    @PatchMapping("/reviews/{id}/reject")
    public ResponseEntity<ReviewResponse> reject(@PathVariable Long id) {
        return ResponseEntity.ok(reviewSvc.setStatus(id, ReviewStatus.REJECTED));
    }

    @DeleteMapping("/reviews/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        reviewSvc.deleteAny(id);
        return ResponseEntity.ok(Map.of("message", "Deleted"));
    }
}
