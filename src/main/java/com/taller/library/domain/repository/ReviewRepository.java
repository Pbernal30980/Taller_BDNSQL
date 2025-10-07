package com.taller.library.domain.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.taller.library.domain.entity.Book.Review;

public interface ReviewRepository extends MongoRepository<Review, String> {
    List<Review> findByBookId(String bookId);
    List<Review> findByUserId(String userId);
}
