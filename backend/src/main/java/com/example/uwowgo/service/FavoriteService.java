package com.example.uwowgo.service;

import com.example.uwowgo.dto.FavoriteDto;
import java.util.List;
import java.util.Map;

public interface FavoriteService {
    List<Map<String, Object>> listByUser(Long userId);

    void add(FavoriteDto.SaveRequest request);

    void remove(Long userId, Long productId);
}
