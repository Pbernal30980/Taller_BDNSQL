package com.taller.library.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.taller.library.application.ReviewService;
import com.taller.library.controllers.mappers.ReviewMapper;
import com.taller.library.controllers.request.ReviewRequest;
import com.taller.library.controllers.response.PagedResponse;
import com.taller.library.controllers.response.ReviewResponse;



import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/reviews")
@Tag(name = "Reseñas", description = "API para la gestión de reseñas de libros")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse createReview(@Valid @RequestBody ReviewRequest reviewRequest) {
        var review = reviewService.createReview(ReviewMapper.toEntity(reviewRequest));
        return ReviewMapper.toResponse(review);
    }

    @GetMapping("/book/{bookId}")
    public PagedResponse<ReviewResponse> getReviewsByBook(
            @PathVariable String bookId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var result = reviewService.getReviewsByBook(bookId, page, size);
        return new PagedResponse<>(result.getContent().stream().map(ReviewMapper::toResponse).toList(), result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages(), result.isLast());
    }

    @GetMapping("/user/{userId}")
    public PagedResponse<ReviewResponse> getReviewsByUser(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var result = reviewService.getReviewsByUser(userId, page, size);
        return new PagedResponse<>(result.getContent().stream().map(ReviewMapper::toResponse).toList(), result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages(), result.isLast());
    }

    @GetMapping("/book/{bookId}/average-rating")
    public double getAverageRatingByBook(@PathVariable String bookId) {
        return reviewService.getAverageRatingByBook(bookId);
    }
}
