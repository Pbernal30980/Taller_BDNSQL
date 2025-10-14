package com.taller.library.domain.repository;

import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.LookupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Repository;

import lombok.AllArgsConstructor;

@Repository
@AllArgsConstructor
public class BookCustomRepository {

    private final MongoTemplate mongoTemplate;

    public Document findBookWithAllReviews(String bookId) {
        
        MatchOperation matchBook = Aggregation.match(Criteria.where("_id").is(bookId));

      
        LookupOperation lookupReviews = LookupOperation.newLookup()
                .from("reviews")         
                .localField("_id")        
                .foreignField("bookId")   
                .as("reviews");           

       
        Aggregation aggregation = Aggregation.newAggregation(matchBook, lookupReviews);

    
        AggregationResults<Document> results =
                mongoTemplate.aggregate(aggregation, "books", Document.class);

        return results.getUniqueMappedResult();
    }
}
