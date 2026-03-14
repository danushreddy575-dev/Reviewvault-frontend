package com.productreview.microservice.repository;
import com.productreview.microservice.enums.ReviewStatus;
import com.productreview.microservice.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByProductIdAndStatusOrderByCreatedAtDesc(Long productId, ReviewStatus status);
    List<Review> findByProductIdOrderByCreatedAtDesc(Long productId);
    List<Review> findByUserId(Long userId);
    List<Review> findByStatus(ReviewStatus status);
    List<Review> findAllByOrderByCreatedAtDesc();
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.productId = :productId AND r.status = 'APPROVED'")
    Double avgRatingByProduct(Long productId);
    long countByProductIdAndStatus(Long productId, ReviewStatus status);
    long countByStatus(ReviewStatus status);
}
