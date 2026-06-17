package com.example.uwowgo.service;

import java.util.List;
import java.util.Map;

public interface BrowsingHistoryService {
    void record(Long userId, Long productId);

    List<Map<String, Object>> listByUser(Long userId, Integer size);

    void remove(Long userId, Long productId);

    void clear(Long userId);
}
