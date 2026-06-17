package com.example.uwowgo.service;

import com.example.uwowgo.vo.ShopVo;
import java.util.List;

public interface ShopService {
    List<ShopVo.ShopSummary> list(Integer status, Long userId);

    ShopVo.ShopDetail detail(Long id, Long userId);

    List<ShopVo.ShopSummary> listFollowed(Long userId);

    void follow(Long shopId, Long userId);

    void unfollow(Long shopId, Long userId);
}
