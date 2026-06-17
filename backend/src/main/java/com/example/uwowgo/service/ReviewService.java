package com.example.uwowgo.service;

import com.example.uwowgo.common.PageResult;
import com.example.uwowgo.dto.ReviewDto;
import com.example.uwowgo.vo.ReviewVo;
import java.util.List;

public interface ReviewService {
    ReviewVo.ReviewItem create(ReviewDto.SaveRequest request);

    ReviewVo.ReviewItem append(Long reviewId, ReviewDto.AppendRequest request);

    ReviewVo.ReviewItem reply(Long reviewId, ReviewDto.ReplyRequest request, Long operatorId, String operatorRole);

    List<ReviewVo.ReviewItem> getProductReviews(Long productId);

    List<ReviewVo.ReviewItem> getUserReviews(Long userId);

    PageResult<ReviewVo.ReviewItem> getAdminReviews(Long shopId, Long productId, int page, int size);
}
