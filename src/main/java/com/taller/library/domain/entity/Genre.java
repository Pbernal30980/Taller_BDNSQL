package com.taller.library.domain.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.taller.library.domain.model.BookSummary;

import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "genres")
@Schema(description = "Entidad que representa un género literario y los libros que pertenecen a él")
public class Genre {

    @Id
    private String id;

    @NotBlank(message = "El nombre del género es obligatorio")
    @Indexed(unique = true)
    @Schema(description = "Nombre del género", example = "Ciencia Ficción")
    private String name;

    @Schema(description = "Breve descripción del género")
    private String description;

    @Builder.Default
    @Schema(description = "Lista de libros que pertenecen a este género")
    private List<BookSummary> books = new ArrayList<>();

}
