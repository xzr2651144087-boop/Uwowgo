package com.example.uwowgo.repository;

import com.example.uwowgo.entity.ReviewImage;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

public interface ReviewImageRepository extends JpaRepository<ReviewImage, Long> {
    List<ReviewImage> findByReviewIdInOrderBySortOrderAscIdAsc(Collection<Long> reviewIds);

    List<ReviewImage> findByReviewIdOrderBySortOrderAscIdAsc(Long reviewId);

    @Transactional
    void deleteByReviewIdAndImageStage(Long reviewId, String imageStage);
}
