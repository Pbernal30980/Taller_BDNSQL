package com.taller.library.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.taller.library.application.AuthorService;
import com.taller.library.controllers.request.AuthorUpdateRequest;
import com.taller.library.controllers.response.AuthorResponse;

import jakarta.validation.Valid;
import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/authors")
@Tag(name = "Autores", description = "API para la gestión de autores")
@RequiredArgsConstructor
public class AuthorController {

    private final AuthorService authorService;

    @GetMapping
    @Operation(summary = "Obtener todos los autores")
    @ApiResponse(responseCode = "200", description = "Lista de autores obtenida exitosamente")
    public ResponseEntity<List<AuthorResponse>> getAllAuthors() {
        return ResponseEntity.ok(authorService.getAllAuthors());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un autor por su ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Autor encontrado"),
        @ApiResponse(responseCode = "404", description = "Autor no encontrado")
    })
    public ResponseEntity<AuthorResponse> getAuthorById(@PathVariable String id) {
        return ResponseEntity.ok(authorService.getAuthorById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un autor existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Autor actualizado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
        @ApiResponse(responseCode = "404", description = "Autor no encontrado")
    })
    public ResponseEntity<AuthorResponse> updateAuthor(
            @PathVariable String id,
            @Valid @RequestBody AuthorUpdateRequest authorRequest) {
        return ResponseEntity.ok(authorService.updateAuthor(id, authorRequest));
    }
}
