package com.taller.library.domain.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import com.taller.library.domain.entity.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {

    /**
     * Busca un usuario por su nombre de usuario
     * 
     * @param username Nombre de usuario a buscar
     * @return Optional con el usuario si se encuentra
     */
    Optional<User> findByUsername(String username);

    /**
     * Busca un usuario por su email
     * 
     * @param email Email del usuario a buscar
     * @return Optional con el usuario si se encuentra
     */
    Optional<User> findByEmail(String email);

    /**
     * Verifica si existe un usuario con el username especificado
     * 
     * @param username Username a verificar
     * @return true si existe, false en caso contrario
     */
    boolean existsByUsername(String username);

    /**
     * Verifica si existe un usuario con el email especificado
     * 
     * @param email Email a verificar
     * @return true si existe, false en caso contrario
     */
    boolean existsByEmail(String email);

    /**
     * Busca usuarios por nombre o apellido (búsqueda insensible a
     * mayúsculas/minúsculas)
     * 
     * @param firstName Nombre a buscar
     * @param lastName  Apellido a buscar
     * @return Lista de usuarios que coinciden
     */
    List<User> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String firstName, String lastName);

    /**
     * Busca usuarios activos
     * 
     * @param isActive Estado de actividad del usuario
     * @return Lista de usuarios con el estado especificado
     */
    List<User> findByIsActive(Boolean isActive);

    /**
     * Busca usuarios por rol
     * 
     * @param role Rol del usuario
     * @return Lista de usuarios con el rol especificado
     */
    List<User> findByRole(User.UserRole role);

    /**
     * Busca usuarios creados después de una fecha específica
     * 
     * @param date Fecha límite
     * @return Lista de usuarios creados después de la fecha
     */
    @Query("{ 'createdAt': { $gte: ?0 } }")
    List<User> findByCreatedAtAfter(LocalDateTime date);

    /**
     * Busca usuarios que han iniciado sesión recientemente
     * 
     * @param date Fecha límite para considerar "reciente"
     * @return Lista de usuarios con inicio de sesión reciente
     */
    @Query("{ 'lastLoginAt': { $gte: ?0 } }")
    List<User> findByLastLoginAtAfter(LocalDateTime date);

    /**
     * Busca usuarios que tienen libros favoritos
     * 
     * @return Lista de usuarios con al menos un libro favorito
     */
    @Query("{ 'favoriteBooks': { $exists: true, $not: { $size: 0 } } }")
    List<User> findUsersWithFavoriteBooks();

    /**
     * Busca usuarios que tienen un libro específico en sus favoritos
     * 
     * @param bookId ID del libro a buscar en favoritos
     * @return Lista de usuarios que tienen el libro en favoritos
     */
    @Query("{ 'favoriteBooks.bookId': ?0 }")
    List<User> findByFavoriteBooksContaining(String bookId);

    /**
     * Cuenta usuarios activos
     * 
     * @return Cantidad de usuarios activos
     */
    @Query(value = "{ 'isActive': true }", count = true)
    long countActiveUsers();

    /**
     * Cuenta usuarios por rol
     * 
     * @param role Rol a contar
     * @return Cantidad de usuarios con el rol especificado
     */
    long countByRole(User.UserRole role);

    /**
     * Busca usuarios por email y username (para validaciones de unicidad)
     * 
     * @param email    Email a buscar
     * @param username Username a buscar
     * @return Lista de usuarios que coinciden con email O username
     */
    @Query("{ $or: [ { 'email': ?0 }, { 'username': ?1 } ] }")
    List<User> findByEmailOrUsername(String email, String username);

    /**
     * Elimina usuarios inactivos más antiguos que una fecha específica
     * 
     * @param date Fecha límite
     * @return Cantidad de usuarios eliminados
     */
    @Query(value = "{ 'isActive': false, 'updatedAt': { $lt: ?0 } }", delete = true)
    long deleteInactiveUsersBefore(LocalDateTime date);

    /**
     * Busca usuarios por fragmento de texto en nombre, apellido, username o email
     * 
     * @param searchTerm Término de búsqueda
     * @return Lista de usuarios que coinciden
     */
    @Query("{ $or: [ " +
            "{ 'firstName': { $regex: ?0, $options: 'i' } }, " +
            "{ 'lastName': { $regex: ?0, $options: 'i' } }, " +
            "{ 'username': { $regex: ?0, $options: 'i' } }, " +
            "{ 'email': { $regex: ?0, $options: 'i' } } " +
            "] }")
    List<User> searchUsers(String searchTerm);
}