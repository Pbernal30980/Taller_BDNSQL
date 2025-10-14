package com.taller.library.domain.entity;

import io.swagger.v3.oas.annotations.media.Schema;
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

import com.taller.library.domain.model.BookSummary;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "users")
@Schema(description = "Entidad que representa a un usuario del sistema de biblioteca")
public class User {

    @Id
    @Schema(description = "ID único del usuario", example = "60c72b2f9b1d8c001f8e4a3c")
    private String id;

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 3, max = 30, message = "El nombre de usuario debe tener entre 3 y 30 caracteres")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "El nombre de usuario solo puede contener letras, números y guiones bajos")
    @Indexed(unique = true)
    @Schema(description = "Nombre de usuario único", example = "usuario123")
    private String username;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El formato del email no es válido")
    @Size(max = 100, message = "El email no puede exceder 100 caracteres")
    @Indexed(unique = true)
    @Schema(description = "Dirección de correo electrónico única", example = "usuario@ejemplo.com")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, max = 100, message = "La contraseña debe tener entre 8 y 100 caracteres")
    @Schema(description = "Contraseña del usuario (se almacenará encriptada)", example = "password123")
    private String password;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres")
    @Schema(description = "Nombre del usuario", example = "Juan")
    private String firstName;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(min = 2, max = 50, message = "El apellido debe tener entre 2 y 50 caracteres")
    @Schema(description = "Apellido del usuario", example = "Pérez")
    private String lastName;

    @Past(message = "La fecha de nacimiento debe ser anterior a la fecha actual")
    @Schema(description = "Fecha de nacimiento del usuario", example = "1990-05-15")
    private LocalDate birthDate;

    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "El formato del teléfono no es válido")
    @Schema(description = "Número de teléfono del usuario", example = "+573001234567")
    private String phoneNumber;

    @Size(max = 200, message = "La biografía no puede exceder 200 caracteres")
    @Schema(description = "Biografía breve del usuario", example = "Amante de la lectura y la literatura clásica")
    private String biography;

    @Builder.Default
    @Schema(description = "Indica si el usuario está activo en el sistema")
    private Boolean isActive = true;

    @Builder.Default
    @Schema(description = "Rol del usuario en el sistema", example = "USER")
    private UserRole role = UserRole.USER;

    @Builder.Default
    @Schema(description = "Lista de libros favoritos del usuario")
    private List<BookSummary> favoriteBooks = new ArrayList<>();

    @CreatedDate
    @Schema(description = "Fecha y hora de creación del usuario")
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Schema(description = "Fecha y hora de última actualización del usuario")
    private LocalDateTime updatedAt;

    @Schema(description = "Fecha y hora del último inicio de sesión")
    private LocalDateTime lastLoginAt;

    // Método de conveniencia para obtener el nombre completo
    @Schema(description = "Nombre completo del usuario", example = "Juan Pérez")
    public String getFullName() {
        return firstName + " " + lastName;
    }

    // Método de conveniencia para verificar si tiene libros favoritos
    public boolean hasFavoriteBooks() {
        return favoriteBooks != null && !favoriteBooks.isEmpty();
    }

    // Método de conveniencia para obtener la cantidad de libros favoritos
    public int getFavoriteBooksCount() {
        return favoriteBooks != null ? favoriteBooks.size() : 0;
    }

    // Enumeración para los roles de usuario
    public enum UserRole {
        @Schema(description = "Usuario regular")
        USER,
        @Schema(description = "Administrador del sistema")
        ADMIN,
        @Schema(description = "Bibliotecario")
        LIBRARIAN
    }
}