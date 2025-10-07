package com.taller.library.domain.entity;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "books")
public class Book {
    @Id
    private String id;

    @NotBlank(message = "El título es obligatorio")
    @Size(min = 1, max = 200, message = "El título debe tener entre 1 y 200 caracteres")
    private String title;

    @NotBlank(message = "La sinopsis es obligatoria")
    @Size(min = 10, max = 2000, message = "La sinopsis debe tener entre 10 y 2000 caracteres")
    private String synopsis;

    @NotEmpty(message = "Debe especificar al menos un género")
    private Set<@NotBlank(message = "El género no puede estar vacío") String> genres;

    @NotBlank(message = "El ISBN es obligatorio")
    @Pattern(regexp = "^(?=(?:\\D*\\d){10}(?:(?:\\D*\\d){3})?$)[\\d-]+",
             message = "El ISBN debe tener 10 o 13 dígitos numéricos (guiones opcionales)")
    @Indexed(unique = true)
    private String isbn;

    @NotBlank(message = "El autor es obligatorio")
    private String author;

    @NotBlank(message = "La editorial es obligatoria")
    private String publisher;

    @NotNull(message = "La fecha de publicación es obligatoria")
    @PastOrPresent(message = "La fecha de publicación no puede ser futura")
    private LocalDate publicationDate;

    @Min(value = 1, message = "El número de páginas debe ser al menos 1")
    private Integer pageCount;

    private String language;
    private String coverImageUrl;
    private Double averageRating;
    private Integer ratingsCount;
    private List<Review> reviews;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Review {
        private String userId;
        private String userName;
        @Min(1) @Max(5)
        private Integer rating;
        private String comment;
        private LocalDateTime reviewDate;
    }
}
