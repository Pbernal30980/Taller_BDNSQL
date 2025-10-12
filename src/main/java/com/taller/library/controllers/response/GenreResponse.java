package com.taller.library.controllers.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

import com.taller.library.domain.model.BookSummary;

@Data
@Builder
public class GenreResponse {
    private String id;
    private String name;
    private String description;
    private List<BookSummary> books;
}
