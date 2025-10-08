package com.taller.library.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.taller.library.application.BookService;
import com.taller.library.application.GenreService;
import com.taller.library.controllers.request.UpdateGenreRequest;
import com.taller.library.controllers.response.BookResponse;
import com.taller.library.controllers.response.GenreResponse;
import com.taller.library.domain.entity.Genre;
import com.taller.library.domain.repository.GenreRepository;
import com.taller.library.exception.GenreNotFoundException;

@RestController
@RequestMapping("/api/v1/genres")
@Tag(name = "Géneros", description = "API para la gestión de géneros literarios")
@RequiredArgsConstructor
public class GenreController {

    private final GenreService genreService;
    private final GenreRepository genreRepository;
    private final BookService bookService;

    @GetMapping("/{name}")
    @Operation(summary = "Buscar un género y los libros asociados por su nombre")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Género encontrado"),
        @ApiResponse(responseCode = "404", description = "Género no encontrado")
    })
    public ResponseEntity<GenreResponse> getGenreByName(@PathVariable String name) {
        return genreRepository.findByName(name)
                .map(this::mapToGenreResponse)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new GenreNotFoundException("Género no encontrado: " + name));
    }

    @PutMapping("/{name}")
    @Operation(summary = "Actualizar la descripción de un género")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Descripción del género actualizada exitosamente"),
        @ApiResponse(responseCode = "404", description = "Género no encontrado")
    })
    public ResponseEntity<GenreResponse> updateGenreDescription(
            @PathVariable String name,
            @Valid @RequestBody UpdateGenreRequest request) {
        Genre updatedGenre = genreService.updateGenreDescription(name, request.getDescription());
        return ResponseEntity.ok(mapToGenreResponse(updatedGenre));
    }

    /*@GetMapping("/{name}/books-by-query")
    @Operation(summary = "Buscar libros por género (consulta directa a libros)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Libros encontrados para el género"),
            @ApiResponse(responseCode = "404", description = "Género no encontrado o sin libros asociados")
    })
    public ResponseEntity<List<BookResponse>> getBooksByGenreQuery(@PathVariable String name) {
        List<BookResponse> books = bookService.findBooksByGenre(name);
        if (books.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(books);
    }*/

    @GetMapping("/{name}/books-in-memory")
    @Operation(summary = "Buscar libros por género (filtrado en memoria)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Libros encontrados para el género"),
            @ApiResponse(responseCode = "404", description = "Género no encontrado o sin libros asociados")
    })
    public ResponseEntity<List<BookResponse>> getBooksByGenreInMemoryQuery(@PathVariable String name) {
        List<BookResponse> books = bookService.findBooksByGenreInMemory(name);
        if (books.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(books);
    }

    private GenreResponse mapToGenreResponse(Genre genre) {
        return GenreResponse.builder()
                .id(genre.getId())
                .name(genre.getName())
                .description(genre.getDescription())
                .books(genre.getBooks())
                .build();
    }
}
