package com.productreview.microservice.service;

import com.productreview.microservice.dto.ReviewRequest;
import com.productreview.microservice.dto.ReviewResponse;
import com.productreview.microservice.enums.ReviewStatus;
import com.productreview.microservice.model.Review;
import com.productreview.microservice.model.User;
import com.productreview.microservice.repository.ReviewRepository;
import com.productreview.microservice.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewService {
    private final ReviewRepository reviewRepo;
    private final UserRepository userRepo;

    public ReviewService(ReviewRepository reviewRepo, UserRepository userRepo) {
        this.reviewRepo = reviewRepo;
        this.userRepo = userRepo;
    }

    public List<ReviewResponse> getApprovedByProduct(Long pid) {
        return reviewRepo.findByProductIdAndStatusOrderByCreatedAtDesc(pid, ReviewStatus.APPROVED)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<ReviewResponse> getMyReviews(String username) {
        User u = findUser(username);
        return reviewRepo.findByUserId(u.getId()).stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<ReviewResponse> getAllReviews() {
        return reviewRepo.findAllByOrderByCreatedAtDesc().stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<ReviewResponse> getByStatus(ReviewStatus s) {
        return reviewRepo.findByStatus(s).stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public ReviewResponse create(ReviewRequest req, String username) {
        User u = findUser(username);
        Review r = new Review();
        r.setProductId(req.getProductId());
        r.setUser(u);
        r.setTitle(req.getTitle());
        r.setContent(req.getContent());
        r.setRating(req.getRating());
        r.setStatus(ReviewStatus.PENDING);
        return toDto(reviewRepo.save(r));
    }

    @Transactional
    public ReviewResponse update(Long id, ReviewRequest req, String username, boolean isAdmin) {
        Review r = findReview(id);
        if (!isAdmin && !r.getUser().getUsername().equals(username)) {
            throw new AccessDeniedException("You can only edit your own reviews");
        }
        r.setTitle(req.getTitle());
        r.setContent(req.getContent());
        r.setRating(req.getRating());
        if (!isAdmin) {
            r.setStatus(ReviewStatus.PENDING);
        }
        return toDto(reviewRepo.save(r));
    }

    @Transactional
    public void delete(Long id, String username, boolean isAdmin) {
        Review r = findReview(id);
        if (!isAdmin && !r.getUser().getUsername().equals(username)) {
            throw new AccessDeniedException("You can only delete your own reviews");
        }
        reviewRepo.delete(r);
    }

    @Transactional
    public void deleteAny(Long id) {
        reviewRepo.delete(findReview(id));
    }

    @Transactional
    public ReviewResponse setStatus(Long id, ReviewStatus status) {
        Review r = findReview(id);
        r.setStatus(status);
        return toDto(reviewRepo.save(r));
    }

    public Double avgRating(Long pid) {
        return reviewRepo.avgRatingByProduct(pid);
    }

    public long approvedCount(Long pid) {
        return reviewRepo.countByProductIdAndStatus(pid, ReviewStatus.APPROVED);
    }

    private Review findReview(Long id) {
        return reviewRepo.findById(id).orElseThrow(() -> new EntityNotFoundException("Review not found: " + id));
    }

    private User findUser(String username) {
        return userRepo.findByUsername(username).orElseThrow(() -> new EntityNotFoundException("User not found"));
    }

    public ReviewResponse toDto(Review r) {
        ReviewResponse response = new ReviewResponse();
        response.setId(r.getId());
        response.setProductId(r.getProductId());
        response.setUserId(r.getUser().getId());
        response.setUsername(r.getUser().getUsername());
        response.setUserFullName(r.getUser().getFullName());
        response.setTitle(r.getTitle());
        response.setContent(r.getContent());
        response.setRating(r.getRating());
        response.setStatus(r.getStatus().name());
        response.setCreatedAt(r.getCreatedAt());
        response.setUpdatedAt(r.getUpdatedAt());
        return response;
    }
}
