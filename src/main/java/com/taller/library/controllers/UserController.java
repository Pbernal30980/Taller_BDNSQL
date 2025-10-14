package com.taller.library.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.taller.library.application.UserService;
import com.taller.library.controllers.request.UserRequest;
import com.taller.library.controllers.request.UserUpdateRequest;
import com.taller.library.controllers.response.UserResponse;
import com.taller.library.domain.entity.User;
import com.taller.library.domain.model.BookSummary;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Usuarios", description = "API para la gestión de usuarios y sus favoritos")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // ========== OPERACIONES CRUD DE USUARIOS ==========

    @PostMapping
    @Operation(summary = "Crear un nuevo usuario", description = "Crea un nuevo usuario en el sistema. El username y email deben ser únicos.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuario creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "409", description = "Ya existe un usuario con el mismo email o username")
    })
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRequest userRequest) {
        UserResponse response = userService.createUser(userRequest);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Obtener todos los usuarios", description = "Obtiene una lista de todos los usuarios registrados en el sistema.")
    @ApiResponse(responseCode = "200", description = "Lista de usuarios obtenida exitosamente")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un usuario por su ID", description = "Obtiene los detalles de un usuario específico por su ID único.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<UserResponse> getUserById(
            @Parameter(description = "ID único del usuario", example = "60c72b2f9b1d8c001f8e4a3c") @PathVariable String id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping("/username/{username}")
    @Operation(summary = "Obtener un usuario por su username", description = "Busca un usuario específico por su nombre de usuario único.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<UserResponse> getUserByUsername(
            @Parameter(description = "Nombre de usuario único", example = "usuario123") @PathVariable String username) {
        return ResponseEntity.ok(userService.getUserByUsername(username));
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Obtener un usuario por su email", description = "Busca un usuario específico por su dirección de correo electrónico.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<UserResponse> getUserByEmail(
            @Parameter(description = "Dirección de correo electrónico", example = "usuario@ejemplo.com") @PathVariable String email) {
        return ResponseEntity.ok(userService.getUserByEmail(email));
    }

    @GetMapping("/search")
    @Operation(summary = "Buscar usuarios por término de búsqueda", description = "Busca usuarios por nombre, apellido, username o email que contengan el término especificado.")
    @ApiResponse(responseCode = "200", description = "Búsqueda completada")
    public ResponseEntity<List<UserResponse>> searchUsers(
            @Parameter(description = "Término de búsqueda", example = "Juan") @RequestParam String query) {
        return ResponseEntity.ok(userService.searchUsers(query));
    }

    @GetMapping("/active")
    @Operation(summary = "Obtener usuarios activos", description = "Obtiene una lista de todos los usuarios que están activos en el sistema.")
    @ApiResponse(responseCode = "200", description = "Lista de usuarios activos obtenida exitosamente")
    public ResponseEntity<List<UserResponse>> getActiveUsers() {
        return ResponseEntity.ok(userService.getActiveUsers());
    }

    @GetMapping("/role/{role}")
    @Operation(summary = "Obtener usuarios por rol", description = "Obtiene una lista de usuarios que tienen un rol específico.")
    @ApiResponse(responseCode = "200", description = "Lista de usuarios por rol obtenida exitosamente")
    public ResponseEntity<List<UserResponse>> getUsersByRole(
            @Parameter(description = "Rol del usuario", example = "USER") @PathVariable User.UserRole role) {
        return ResponseEntity.ok(userService.getUsersByRole(role));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un usuario existente", description = "Actualiza los datos de un usuario existente. Solo se actualizarán los campos proporcionados.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario actualizado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
            @ApiResponse(responseCode = "409", description = "El email o username ya está en uso por otro usuario")
    })
    public ResponseEntity<UserResponse> updateUser(
            @Parameter(description = "ID único del usuario", example = "60c72b2f9b1d8c001f8e4a3c") @PathVariable String id,
            @Valid @RequestBody UserUpdateRequest userUpdateRequest) {
        return ResponseEntity.ok(userService.updateUser(id, userUpdateRequest));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un usuario", description = "Elimina permanentemente un usuario del sistema.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Usuario eliminado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public void deleteUser(
            @Parameter(description = "ID único del usuario", example = "60c72b2f9b1d8c001f8e4a3c") @PathVariable String id) {
        userService.deleteUser(id);
    }

    // ========== ENDPOINTS PARA GESTIÓN DE FAVORITOS ==========

    @PostMapping("/{userId}/favorites/{bookId}")
    @Operation(summary = "Agregar libro a favoritos", description = "Agrega un libro específico a la lista de favoritos del usuario.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Libro agregado a favoritos exitosamente"),
            @ApiResponse(responseCode = "400", description = "El libro ya está en favoritos"),
            @ApiResponse(responseCode = "404", description = "Usuario o libro no encontrado")
    })
    public ResponseEntity<UserResponse> addBookToFavorites(
            @Parameter(description = "ID único del usuario", example = "60c72b2f9b1d8c001f8e4a3c") @PathVariable String userId,
            @Parameter(description = "ID único del libro", example = "60c72b2f9b1d8c001f8e4a3d") @PathVariable String bookId) {
        return ResponseEntity.ok(userService.addBookToFavorites(userId, bookId));
    }

    @DeleteMapping("/{userId}/favorites/{bookId}")
    @Operation(summary = "Remover libro de favoritos", description = "Remueve un libro específico de la lista de favoritos del usuario.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Libro removido de favoritos exitosamente"),
            @ApiResponse(responseCode = "400", description = "El libro no está en favoritos"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<UserResponse> removeBookFromFavorites(
            @Parameter(description = "ID único del usuario", example = "60c72b2f9b1d8c001f8e4a3c") @PathVariable String userId,
            @Parameter(description = "ID único del libro", example = "60c72b2f9b1d8c001f8e4a3d") @PathVariable String bookId) {
        return ResponseEntity.ok(userService.removeBookFromFavorites(userId, bookId));
    }

    @GetMapping("/{userId}/favorites")
    @Operation(summary = "Obtener libros favoritos de un usuario", description = "Obtiene la lista completa de libros favoritos de un usuario específico.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de favoritos obtenida exitosamente"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<List<BookSummary>> getUserFavoriteBooks(
            @Parameter(description = "ID único del usuario", example = "60c72b2f9b1d8c001f8e4a3c") @PathVariable String userId) {
        return ResponseEntity.ok(userService.getUserFavoriteBooks(userId));
    }

    // ========== ENDPOINTS AUXILIARES ==========

    @PatchMapping("/{userId}/last-login")
    @Operation(summary = "Actualizar último login", description = "Actualiza la fecha y hora del último inicio de sesión del usuario.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Último login actualizado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<UserResponse> updateLastLogin(
            @Parameter(description = "ID único del usuario", example = "60c72b2f9b1d8c001f8e4a3c") @PathVariable String userId) {
        return ResponseEntity.ok(userService.updateLastLogin(userId));
    }
}