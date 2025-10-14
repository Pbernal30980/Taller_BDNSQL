package com.taller.library.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taller.library.controllers.request.UserRequest;
import com.taller.library.controllers.request.UserUpdateRequest;
import com.taller.library.controllers.response.UserResponse;
import com.taller.library.domain.entity.Book;
import com.taller.library.domain.entity.User;
import com.taller.library.domain.model.BookSummary;
import com.taller.library.domain.repository.BookRepository;
import com.taller.library.domain.repository.ReviewRepository;
import com.taller.library.domain.repository.LoanRepository;
import com.taller.library.domain.repository.UserRepository;
import com.taller.library.exception.BookNotFoundException;
import com.taller.library.exception.FavoriteOperationException;
import com.taller.library.exception.UserAlreadyExistsException;
import com.taller.library.exception.UserNotFoundException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final MongoTemplate mongoTemplate;
    private final ReviewRepository reviewRepository;
    private final LoanRepository loanRepository;

    @Transactional
    @CacheEvict(value = { "users", "usersBySearch", "activeUsers" }, allEntries = true)
    public UserResponse createUser(UserRequest request) {
        // Verificar si ya existe un usuario con el mismo email o username
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Ya existe un usuario con el email: " + request.getEmail());
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException("Ya existe un usuario con el username: " + request.getUsername());
        }

        // Mapear UserRequest a la entidad User
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(request.getPassword()) // En un sistema real, aquí se encriptaría la contraseña
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .birthDate(request.getBirthDate())
                .phoneNumber(request.getPhoneNumber())
                .biography(request.getBiography())
                .role(request.getRole() != null ? request.getRole() : User.UserRole.USER)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Guardar el usuario
        User savedUser = userRepository.save(user);
        log.info("Usuario creado con ID: {} y username: {}", savedUser.getId(), savedUser.getUsername());

        // Convertir a DTO y retornar
        return mapToUserResponse(savedUser);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "users")
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "usersById", key = "#id")
    public UserResponse getUserById(String id) {
        return userRepository.findById(id)
                .map(this::mapToUserResponse)
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado con ID: " + id));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "usersByUsername", key = "#username")
    public UserResponse getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(this::mapToUserResponse)
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado con username: " + username));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "usersByEmail", key = "#email")
    public UserResponse getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(this::mapToUserResponse)
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado con email: " + email));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "usersBySearch", key = "#query")
    public List<UserResponse> searchUsers(String query) {
        return userRepository.searchUsers(query)
                .stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "activeUsers")
    public List<UserResponse> getActiveUsers() {
        return userRepository.findByIsActive(true)
                .stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getUsersByRole(User.UserRole role) {
        return userRepository.findByRole(role)
                .stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "users", allEntries = true),
            @CacheEvict(value = "usersById", key = "#id"),
            @CacheEvict(value = "usersBySearch", allEntries = true),
            @CacheEvict(value = "activeUsers", allEntries = true)
    })
    public UserResponse updateUser(String id, UserUpdateRequest request) {
        return userRepository.findById(id)
                .map(user -> {
                    var originUserName = user.getUsername();
                    // Verificar unicidad del email si se está cambiando
                    if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
                        if (userRepository.existsByEmail(request.getEmail())) {
                            throw new UserAlreadyExistsException(
                                    "Ya existe un usuario con el email: " + request.getEmail());
                        }
                        user.setEmail(request.getEmail());
                    }

                    // Verificar unicidad del username si se está cambiando
                    if (request.getUsername() != null && !request.getUsername().equals(user.getUsername())) {
                        if (userRepository.existsByUsername(request.getUsername())) {
                            throw new UserAlreadyExistsException(
                                    "Ya existe un usuario con el username: " + request.getUsername());
                        }
                        user.setUsername(request.getUsername());
                    }

                    // Actualizar campos solo si no son null
                    if (request.getPassword() != null) {
                        user.setPassword(request.getPassword()); // En un sistema real, aquí se encriptaría
                    }
                    if (request.getFirstName() != null) {
                        user.setFirstName(request.getFirstName());
                    }
                    if (request.getLastName() != null) {
                        user.setLastName(request.getLastName());
                    }
                    if (request.getBirthDate() != null) {
                        user.setBirthDate(request.getBirthDate());
                    }
                    if (request.getPhoneNumber() != null) {
                        user.setPhoneNumber(request.getPhoneNumber());
                    }
                    if (request.getBiography() != null) {
                        user.setBiography(request.getBiography());
                    }
                    if (request.getIsActive() != null) {
                        user.setIsActive(request.getIsActive());
                    }
                    if (request.getRole() != null) {
                        user.setRole(request.getRole());
                    }

                    user.setUpdatedAt(LocalDateTime.now());

                    if (!originUserName.equals(user.getUsername())) {
                        reviewRepository.updateUserNameInReviews(user.getId(), user.getUsername());
                        loanRepository.updateUserNameInLoans(user.getId(), user.getUsername());
                    }

                    // Guardar el usuario actualizado
                    User updatedUser = userRepository.save(user);
                    log.info("Usuario actualizado con ID: {}", id);

                    return mapToUserResponse(updatedUser);
                })
                .orElseThrow(
                        () -> new UserNotFoundException("No se puede actualizar. Usuario no encontrado con ID: " + id));
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "users", allEntries = true),
            @CacheEvict(value = "usersById", key = "#id"),
            @CacheEvict(value = "usersBySearch", allEntries = true),
            @CacheEvict(value = "activeUsers", allEntries = true),
            @CacheEvict(value = "userFavorites", key = "#id")
    })
    public void deleteUser(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(
                        () -> new UserNotFoundException("No se puede eliminar. Usuario no encontrado con ID: " + id));

        userRepository.delete(user);
        log.info("Usuario eliminado con ID: {} y username: {}", id, user.getUsername());
    }

    // ========== MÉTODOS PARA GESTIÓN DE FAVORITOS ==========

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "usersById", key = "#userId"),
            @CacheEvict(value = "userFavorites", key = "#userId")
    })
    public UserResponse addBookToFavorites(String userId, String bookId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado con ID: " + userId));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException("Libro no encontrado con ID: " + bookId));

        // Verificar si el libro ya está en favoritos
        boolean alreadyInFavorites = user.getFavoriteBooks().stream()
                .anyMatch(favorite -> favorite.getBookId().equals(bookId));

        if (alreadyInFavorites) {
            throw new FavoriteOperationException("El libro ya está en la lista de favoritos del usuario");
        }

        // Agregar el libro a favoritos
        BookSummary bookSummary = createBookSummary(book);
        user.getFavoriteBooks().add(bookSummary);
        user.setUpdatedAt(LocalDateTime.now());

        User updatedUser = userRepository.save(user);
        log.info("Libro '{}' agregado a favoritos del usuario '{}'", book.getTitle(), user.getUsername());

        return mapToUserResponse(updatedUser);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "usersById", key = "#userId"),
            @CacheEvict(value = "userFavorites", key = "#userId")
    })
    public UserResponse removeBookFromFavorites(String userId, String bookId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado con ID: " + userId));

        // Verificar si el libro está en favoritos
        boolean isInFavorites = user.getFavoriteBooks().stream()
                .anyMatch(favorite -> favorite.getBookId().equals(bookId));

        if (!isInFavorites) {
            throw new FavoriteOperationException("El libro no está en la lista de favoritos del usuario");
        }

        // Remover el libro de favoritos
        user.getFavoriteBooks().removeIf(favorite -> favorite.getBookId().equals(bookId));
        user.setUpdatedAt(LocalDateTime.now());

        User updatedUser = userRepository.save(user);
        log.info("Libro con ID '{}' removido de favoritos del usuario '{}'", bookId, user.getUsername());

        return mapToUserResponse(updatedUser);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "userFavorites", key = "#userId")
    public List<BookSummary> getUserFavoriteBooks(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado con ID: " + userId));

        return user.getFavoriteBooks();
    }

    @Transactional
    public UserResponse updateLastLogin(String userId) {
        return userRepository.findById(userId)
                .map(user -> {
                    user.setLastLoginAt(LocalDateTime.now());
                    User updatedUser = userRepository.save(user);
                    log.info("Último login actualizado para usuario: {}", user.getUsername());
                    return mapToUserResponse(updatedUser);
                })
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado con ID: " + userId));
    }

    // ========== MÉTODOS AUXILIARES ==========

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .fullName(user.getFullName())
                .birthDate(user.getBirthDate())
                .phoneNumber(user.getPhoneNumber())
                .biography(user.getBiography())
                .isActive(user.getIsActive())
                .role(user.getRole())
                .favoriteBooks(user.getFavoriteBooks())
                .favoriteBooksCount(user.getFavoriteBooksCount())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .lastLoginAt(user.getLastLoginAt())
                .build();
    }

    private BookSummary createBookSummary(Book book) {
        return BookSummary.builder()
                .bookId(book.getId())
                .title(book.getTitle())
                .coverImageUrl(book.getCoverImageUrl())
                .build();
    }
}