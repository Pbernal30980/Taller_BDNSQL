package com.taller.library.application;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.taller.library.domain.entity.Review;
import com.taller.library.domain.repository.BookRepository;
import com.taller.library.domain.repository.ReviewRepository;
import com.taller.library.exception.BookNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookRepository bookRepository;
   // private final UserRepository userRepository;

   
    public Review createReview(Review reviewRequest) {
     
        var book = bookRepository.findById(reviewRequest.getBookId()).orElse(null);
        if (book == null) {
                throw new BookNotFoundException("El libro con ID " + reviewRequest.getBookId() + " no existe.");
        }
      //  var user = userRepository.findById(reviewRequest.getUserId()).orElse(null);

        Review review = Review.builder()
                .bookId(book.getId())
                .bookTitle(book.getTitle())
                //TODO: Remplazar por dato
                .userId(UUID.randomUUID().toString())
                .userName("Nombre de usuario")
                .content(reviewRequest.getContent())
                .rating(reviewRequest.getRating())
                .build();
        var savedReview = reviewRepository.save(review);
        var totalReviews = reviewRepository.countByBookId(book.getId());
        var averageRating = getAverageRatingByBook(book.getId());

        book.setRatingsCount(totalReviews.intValue());
        book.setAverageRating(averageRating);
        bookRepository.save(book);
        return savedReview;
    }

  
    public Page<Review> getReviewsByBook(String bookId, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size);
        return reviewRepository.findByBookId(bookId, pageable);
    }

    public Page<Review> getReviewsByUser(String userId, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size);
        return reviewRepository.findByUserId(userId, pageable);
    }

    public Long getTotalReviewsByBook(String bookId) {
        return reviewRepository.countByBookId(bookId);
    }
    public double getAverageRatingByBook(String bookId) {
        var reviews = reviewRepository.findRatingsByBookId(bookId);

        if (reviews.isEmpty()) return 0.0;

        double avg = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);

        return Math.round(avg * 10.0) / 10.0;
    }

    public void updateBookTitleInReviews(String bookId, String newBookTitle) {
        reviewRepository.updateBookTitleInReviews(bookId, newBookTitle);
    }

    public void updateUserNameInReviews(String userId, String newUserName) {
        reviewRepository.updateUserNameInReviews(userId, newUserName);
    }


}
