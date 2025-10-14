package com.taller.library.controllers.mappers;

import com.taller.library.controllers.request.ReviewRequest;
import com.taller.library.controllers.response.ReviewResponse;
import com.taller.library.domain.entity.Review;

public class ReviewMapper {

    private ReviewMapper() {

    }

    public static ReviewResponse toResponse(Review review) {
        if (review == null) {
            return null;
        }
        return ReviewResponse.builder()
                .id(review.getId())
                .bookId(review.getBookId())
                .bookTitle(review.getBookTitle())
                .userId(review.getUserId())
                .userName(review.getUserName())
                .content(review.getContent())
                .rating(review.getRating())
                .reviewDate(review.getReviewDate())
                .build();
    }

    public static Review toEntity(ReviewRequest reviewRequest) {
        if (reviewRequest == null) {
            return null;
        }
        return Review.builder()
                .bookId(reviewRequest.getBookId())
                .userId(reviewRequest.getUserId())
                .content(reviewRequest.getContent())
                .rating(reviewRequest.getRating())
                .build();
    }
    
}
