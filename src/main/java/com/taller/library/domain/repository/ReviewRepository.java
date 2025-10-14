package com.taller.library.domain.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;

import com.taller.library.domain.entity.Review;

public interface ReviewRepository extends MongoRepository<Review, String> {

    Page<Review> findByBookId(String bookId, Pageable pageable);

    List<Review> findByBookId(String bookId);


    Page<Review> findByUserId(String userId, Pageable pageable);


    Long countByBookId(String bookId);


    @Query(value = "{ 'bookId': ?0 }", fields = "{ 'rating': 1 }")
    List<Review> findRatingsByBookId(String bookId);


    @Query("{ 'userId': ?0 }")
    @Update("{ '$set': { 'userName': ?1 } }")
    void updateUserNameInReviews(String userId, String newUserName);

    @Query("{ 'bookId': ?0 }")
    @Update("{ '$set': { 'bookTitle': ?1 } }")
    void updateBookTitleInReviews(String bookId, String newBookTitle);
}
