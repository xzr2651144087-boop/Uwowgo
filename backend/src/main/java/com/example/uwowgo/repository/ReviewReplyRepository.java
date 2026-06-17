package com.example.uwowgo.repository;

import com.example.uwowgo.entity.ReviewReply;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewReplyRepository extends JpaRepository<ReviewReply, Long> {
    Optional<ReviewReply> findByReviewId(Long reviewId);

    List<ReviewReply> findByReviewIdIn(Collection<Long> reviewIds);
}
