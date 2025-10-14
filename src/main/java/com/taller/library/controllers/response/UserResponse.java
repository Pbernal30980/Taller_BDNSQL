package com.taller.library.controllers.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.taller.library.domain.entity.User;
import com.taller.library.domain.model.BookSummary;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta con los datos del usuario")
public class UserResponse {

    @Schema(description = "ID único del usuario", example = "60c72b2f9b1d8c001f8e4a3c")
    private String id;

    @Schema(description = "Nombre de usuario único", example = "usuario123")
    private String username;

    @Schema(description = "Dirección de correo electrónico única", example = "usuario@ejemplo.com")
    private String email;

    @Schema(description = "Nombre del usuario", example = "Juan")
    private String firstName;

    @Schema(description = "Apellido del usuario", example = "Pérez")
    private String lastName;

    @Schema(description = "Nombre completo del usuario", example = "Juan Pérez")
    private String fullName;

    @Schema(description = "Fecha de nacimiento del usuario", example = "1990-05-15")
    private LocalDate birthDate;

    @Schema(description = "Número de teléfono del usuario", example = "+573001234567")
    private String phoneNumber;

    @Schema(description = "Biografía breve del usuario", example = "Amante de la lectura y la literatura clásica")
    private String biography;

    @Schema(description = "Indica si el usuario está activo en el sistema")
    private Boolean isActive;

    @Schema(description = "Rol del usuario en el sistema", example = "USER")
    private User.UserRole role;

    @Schema(description = "Lista de libros favoritos del usuario")
    private List<BookSummary> favoriteBooks;

    @Schema(description = "Número de libros favoritos del usuario")
    private Integer favoriteBooksCount;

    @Schema(description = "Fecha y hora de creación del usuario")
    private LocalDateTime createdAt;

    @Schema(description = "Fecha y hora de última actualización del usuario")
    private LocalDateTime updatedAt;

    @Schema(description = "Fecha y hora del último inicio de sesión")
    private LocalDateTime lastLoginAt;
}