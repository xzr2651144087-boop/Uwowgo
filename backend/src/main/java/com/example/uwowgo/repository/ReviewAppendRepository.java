package com.example.uwowgo.repository;

import com.example.uwowgo.entity.ReviewAppend;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewAppendRepository extends JpaRepository<ReviewAppend, Long> {
    Optional<ReviewAppend> findByReviewId(Long reviewId);

    List<ReviewAppend> findByReviewIdIn(Collection<Long> reviewIds);
}
