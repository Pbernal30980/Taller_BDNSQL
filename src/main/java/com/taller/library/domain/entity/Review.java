package com.taller.library.domain.entity;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "reviews")
public class Review {
    @Id
    private String id;
    
    @NotBlank(message = "El ID del libro es obligatorio")
    private String bookId;
    @NotBlank(message = "El título del libro es obligatorio")
    private String bookTitle;

    @NotBlank(message = "El ID del usuario es obligatorio")
    private String userId;
    @NotBlank(message = "El nombre del usuario es obligatorio")
    private String userName;

    @NotBlank(message = "El contenido de la reseña es obligatorio")
    @Size(min = 10, max = 2000, message = "La reseña debe tener entre 10 y 2000 caracteres")
    private String content;

    @NotBlank(message = "La calificación es obligatoria")
    @Min(value = 1, message = "La calificación debe ser al menos 1")
    @Max(value = 5, message = "La calificación no puede ser mayor a 5")
    private Integer rating;

    @Builder.Default
    private LocalDateTime reviewDate = LocalDateTime.now();
}
