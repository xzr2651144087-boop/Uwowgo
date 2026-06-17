package com.example.uwowgo.repository;

import com.example.uwowgo.entity.BrowsingHistory;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BrowsingHistoryRepository extends JpaRepository<BrowsingHistory, Long> {
    Optional<BrowsingHistory> findByUserIdAndProductId(Long userId, Long productId);

    List<BrowsingHistory> findByUserIdOrderByUpdatedAtDesc(Long userId);

    void deleteByUserIdAndProductId(Long userId, Long productId);

    void deleteByUserId(Long userId);
}
