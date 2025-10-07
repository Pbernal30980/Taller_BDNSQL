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
@Document(collection = "authors")
@Schema(description = "Entidad que representa a un autor y los libros que ha escrito")
public class Author {

    @Id
    private String id;

    @NotBlank(message = "El nombre del autor es obligatorio")
    @Indexed(unique = true)
    @Schema(description = "Nombre completo del autor", example = "Gabriel García Márquez")
    private String name;

    @Schema(description = "Breve biografía del autor")
    private String biography;

    @Builder.Default
    @Schema(description = "Lista de libros escritos por el autor (datos redundantes para optimizar lecturas)")
    private List<BookSummary> books = new ArrayList<>();
}
