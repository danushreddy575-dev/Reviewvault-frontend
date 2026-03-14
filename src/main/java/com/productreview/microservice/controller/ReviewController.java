package com.productreview.microservice.controller;

import com.productreview.microservice.dto.ReviewRequest;
import com.productreview.microservice.dto.ReviewResponse;
import com.productreview.microservice.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    private final ReviewService svc;

    public ReviewController(ReviewService svc) {
        this.svc = svc;
    }

    @GetMapping("/product/{pid}")
    public ResponseEntity<List<ReviewResponse>> getByProduct(@PathVariable Long pid) {
        return ResponseEntity.ok(svc.getApprovedByProduct(pid));
    }

    @GetMapping("/product/{pid}/stats")
    public ResponseEntity<Map<String, Object>> getStats(@PathVariable Long pid) {
        Double averageRating = Optional.ofNullable(svc.avgRating(pid)).orElse(0.0);
        return ResponseEntity.ok(Map.of(
                "productId", pid,
                "averageRating", averageRating,
                "totalReviews", svc.approvedCount(pid)
        ));
    }

    @GetMapping("/my")
    public ResponseEntity<List<ReviewResponse>> getMy(@AuthenticationPrincipal UserDetails ud) {
        return ResponseEntity.ok(svc.getMyReviews(ud.getUsername()));
    }

    @PostMapping
    public ResponseEntity<ReviewResponse> create(@Valid @RequestBody ReviewRequest req,
                                                 @AuthenticationPrincipal UserDetails ud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(svc.create(req, ud.getUsername()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReviewResponse> update(@PathVariable Long id,
                                                 @Valid @RequestBody ReviewRequest req,
                                                 @AuthenticationPrincipal UserDetails ud) {
        boolean admin = ud.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return ResponseEntity.ok(svc.update(id, req, ud.getUsername(), admin));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id,
                                                      @AuthenticationPrincipal UserDetails ud) {
        boolean admin = ud.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        svc.delete(id, ud.getUsername(), admin);
        return ResponseEntity.ok(Map.of("message", "Deleted"));
    }
}
