package com.taller.library.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taller.library.controllers.request.BookRequest;
import com.taller.library.controllers.response.BookResponse;
import com.taller.library.domain.entity.Author;
import com.taller.library.domain.entity.Book;
import com.taller.library.domain.entity.Genre;
import com.taller.library.domain.entity.Review;
import com.taller.library.domain.entity.User;
import com.taller.library.domain.model.BookSummary;
import com.taller.library.domain.repository.AuthorRepository;
import com.taller.library.domain.repository.BookCustomRepository;
import com.taller.library.domain.repository.BookRepository;
import com.taller.library.domain.repository.GenreRepository;
import com.taller.library.domain.repository.UserRepository;
import com.taller.library.domain.repository.ReviewRepository;
import com.taller.library.exception.BookAlreadyExistsException;
import com.taller.library.exception.BookNotFoundException;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final ReviewRepository reviewRepository;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;
    private final UserRepository userRepository;
    private final MongoTemplate mongoTemplate;
    private final BookCustomRepository bookCustomRepository;

    @Transactional
    @CacheEvict(value = { "books", "BooksBySearch" }, allEntries = true)
    public BookResponse createBook(BookRequest request) {
        // Verificar si ya existe un libro con el mismo ISBN
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new BookAlreadyExistsException("Ya existe un libro con el ISBN: " + request.getIsbn());
        }

        // Mapear BookRequest a la entidad Book
        Book book = Book.builder()
                .title(request.getTitle())
                .synopsis(request.getSynopsis())
                .genres(request.getGenres())
                .isbn(request.getIsbn())
                .author(request.getAuthor())
                .publisher(request.getPublisher())
                .publicationDate(request.getPublicationDate())
                .pageCount(request.getPageCount())
                .language(request.getLanguage())
                .coverImageUrl(request.getCoverImageUrl())
                .averageRating(request.getAverageRating())
                .ratingsCount(request.getRatingsCount())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Guardar el libro
        Book savedBook = bookRepository.save(book);
        log.info("Libro creado con ID: {}", savedBook.getId());

        // Crear o actualizar el autor con el libro nuevo
        updateAuthorWithNewBook(savedBook);

        // Crear o actualizar géneros con el nuevo libro
        updateGenresWithNewBook(savedBook);

        // Convertir a DTO y retornar
        return mapToBookResponse(savedBook);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "books")
    public List<BookResponse> getBooks() {
        return bookRepository.findAll()
                .stream()
                .map(this::mapToBookResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "booksById", key = "#id")
    public BookResponse getBookById(String id) {
        List<Review> reviews = reviewRepository.findByBookId(id);
        
        List<com.taller.library.domain.entity.Book.Review> bookReviews = reviews.stream().map(r -> 
            com.taller.library.domain.entity.Book.Review.builder()
                .userId(r.getUserId())
                .userName(r.getUserName())
                .rating(r.getRating())
                .comment(r.getContent())
                .reviewDate(r.getReviewDate())
                .build()
        ).toList();

        var bookOpt = bookRepository.findById(id);
        if (bookOpt.isPresent()) {
            var book = bookOpt.get();
            book.setReviews(bookReviews);
            return mapToBookResponse(book);
        }
        throw new BookNotFoundException("Libro no encontrado con ID: " + id);
       
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "BooksBySearch", key = "#query")
    public List<BookResponse> searchBooks(String query) {
        // Búsqueda por título, autor o género
        Query searchQuery = new Query();
        Criteria criteria = new Criteria().orOperator(
                Criteria.where("title").regex(query, "i"),
                Criteria.where("author").regex(query, "i"),
                Criteria.where("genres").in(query));
        searchQuery.addCriteria(criteria);

        return mongoTemplate.find(searchQuery, Book.class)
                .stream()
                .map(this::mapToBookResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BookResponse> findBooksByGenre(String genre) {
        return bookRepository.findByGenre(genre)
                .stream()
                .map(this::mapToBookResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BookResponse> findBooksByGenreInMemory(String genre) {
        log.info("Buscando todos los libros y filtrando en memoria por el género: {}", genre);
        return bookRepository.findAll()
                .stream()
                .filter(book -> book.getGenres().contains(genre))
                .map(this::mapToBookResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "books", allEntries = true),
            @CacheEvict(value = "booksById", key = "#id"),
            @CacheEvict(value = "BooksBySearch", allEntries = true),
            @CacheEvict(value = "userFavorites", allEntries = true), // Invalidar caché de favoritos
            @CacheEvict(value = "users", allEntries = true) // Invalidar caché de usuarios
    })
    public void deleteBook(String id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(
                        () -> new BookNotFoundException("No se puede eliminar. Libro no encontrado con ID: " + id));

        // Eliminar el libro del autor
        authorRepository.findByName(book.getAuthor()).ifPresent(author -> {
            author.getBooks().removeIf(summary -> summary.getBookId().equals(id));
            authorRepository.save(author);
        });

        // Eliminar el libro de los géneros
        book.getGenres().forEach(genreName -> genreRepository.findByName(genreName).ifPresent(genre -> {
            genre.getBooks().removeIf(summary -> summary.getBookId().equals(id));
            genreRepository.save(genre);
        }));

        // *** CRÍTICO: Eliminar libro de favoritos de usuarios ***
        removeBookFromAllUserFavorites(id);

        bookRepository.delete(book);
        log.info("Libro eliminado con ID: {}", id);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "books", allEntries = true),
            @CacheEvict(value = "BooksBySearch", allEntries = true),
            @CacheEvict(value = "userFavorites", allEntries = true), // Invalidar caché de favoritos
            @CacheEvict(value = "users", allEntries = true) // Invalidar caché de usuarios
    }, put = {
            @CachePut(value = "booksById", key = "#id")
    })
    public BookResponse updateBook(String id, BookRequest request) {
        return bookRepository.findById(id)
                .map(book -> {
                    // Guardar el nombre del autor original
                    String originalAuthorName = book.getAuthor();
                    Set<String> originalGenres = book.getGenres();
                    var originalTitle = book.getTitle();

                    // Actualizar campos
                    book.setTitle(request.getTitle());
                    book.setSynopsis(request.getSynopsis());
                    book.setGenres(request.getGenres());
                    book.setAuthor(request.getAuthor());
                    book.setPublisher(request.getPublisher());
                    book.setPublicationDate(request.getPublicationDate());
                    book.setPageCount(request.getPageCount());
                    book.setLanguage(request.getLanguage());
                    book.setCoverImageUrl(request.getCoverImageUrl());
                    book.setUpdatedAt(LocalDateTime.now());

                    // Verificar si el ISBN ha cambiado y si ya existe
                    if (!book.getIsbn().equals(request.getIsbn()) &&
                            bookRepository.existsByIsbn(request.getIsbn())) {
                        throw new BookAlreadyExistsException("Ya existe un libro con el ISBN: " + request.getIsbn());
                    }
                    book.setIsbn(request.getIsbn());

                    // Guardar el libro actualizado
                    Book updatedBook = bookRepository.save(book);
                    log.info("Libro actualizado con ID: {}", id);

                    // Actualizar la colección de autores si el autor ha cambiado
                    updateAuthorOnBookUpdate(originalAuthorName, updatedBook);

                    // Actualizar la colección de géneros si los géneros han cambiado
                    updateGenresOnBookUpdate(originalGenres, updatedBook);

                    // *** CRÍTICO: Actualizar datos denormalizados en usuarios (favoritos) ***
                    updateBookSummaryInUserFavorites(updatedBook);
                    if (!originalTitle.equals(updatedBook.getTitle())) {
                        reviewRepository.updateBookTitleInReviews(id, updatedBook.getTitle());
                        log.info("Títulos de reseñas actualizados para el libro ID: {}", updatedBook.getId());
                    }

                    return mapToBookResponse(updatedBook);
                })
                .orElseThrow(
                        () -> new BookNotFoundException("No se puede actualizar. Libro no encontrado con ID: " + id));
    }

    private void updateAuthorWithNewBook(Book book) {
        Author author = authorRepository.findByName(book.getAuthor())
                .orElseGet(() -> Author.builder().name(book.getAuthor()).build());

        BookSummary summary = createBookSummary(book);

        // Evitar duplicados si el libro ya está en la lista
        author.getBooks().removeIf(bookSummary -> bookSummary.getBookId().equals(book.getId()));
        author.getBooks().add(summary);

        authorRepository.save(author);
        log.info("Autor '{}' actualizado con el libro '{}'", author.getName(), book.getTitle());
    }

    private void updateAuthorOnBookUpdate(String originalAuthorName, Book updatedBook) {
        String newAuthorName = updatedBook.getAuthor();

        // Si el nombre del autor no ha cambiado, no se hace nada
        if (originalAuthorName.equals(newAuthorName)) {
            return;
        }

        // Eliminar el libro del autor original
        authorRepository.findByName(originalAuthorName).ifPresent(author -> {
            author.getBooks().removeIf(summary -> summary.getBookId().equals(updatedBook.getId()));
            authorRepository.save(author);
            log.info("Libro '{}' eliminado del autor '{}'", updatedBook.getTitle(), originalAuthorName);
        });

        // Agregar el libro al nuevo autor
        updateAuthorWithNewBook(updatedBook);
    }

    private BookResponse mapToBookResponse(Book book) {
        return BookResponse.builder()
                .id(book.getId())
                .title(book.getTitle())
                .synopsis(book.getSynopsis())
                .genres(book.getGenres())
                .isbn(book.getIsbn())
                .author(book.getAuthor())
                .publisher(book.getPublisher())
                .publicationDate(book.getPublicationDate())
                .pageCount(book.getPageCount())
                .language(book.getLanguage())
                .coverImageUrl(book.getCoverImageUrl())
                .averageRating(book.getAverageRating())
                .reviews(reviewsToResponse(book.getReviews()))
                .ratingsCount(book.getRatingsCount())
                .createdAt(book.getCreatedAt())
                .updatedAt(book.getUpdatedAt())
                .build();
    }

    private List<BookResponse.ReviewResponse> reviewsToResponse(List<Book.Review> reviews) {
        return reviews.stream()
                .map(r -> BookResponse.ReviewResponse.builder()
                        .userId(r.getUserId())
                        .userName(r.getUserName())
                        .rating(r.getRating())
                        .comment(r.getComment())
                        .reviewDate(r.getReviewDate())
                        .build())
                .toList();
    }

    private void updateGenresWithNewBook(Book book) {
        BookSummary summary = createBookSummary(book);
        book.getGenres().forEach(genreName -> {
            Genre genre = genreRepository.findByName(genreName)
                    .orElseGet(() -> Genre.builder().name(genreName).build());

            genre.getBooks().removeIf(bookSummary -> bookSummary.getBookId().equals(book.getId()));
            genre.getBooks().add(summary);
            genreRepository.save(genre);
            log.info("Género '{}' actualizado con el libro '{}'", genreName, book.getTitle());
        });
    }

    private void updateGenresOnBookUpdate(Set<String> originalGenres, Book updatedBook) {
        Set<String> newGenres = updatedBook.getGenres();

        Set<String> originalGenreSet = originalGenres != null ? originalGenres : Collections.emptySet();
        Set<String> newGenreSet = newGenres != null ? newGenres : Collections.emptySet();

        // Géneros eliminados: están en el original pero no en el nuevo
        originalGenreSet.stream()
                .filter(genreName -> !newGenreSet.contains(genreName))
                .forEach(genreName -> genreRepository.findByName(genreName).ifPresent(genre -> {
                    genre.getBooks().removeIf(summary -> summary.getBookId().equals(updatedBook.getId()));
                    genreRepository.save(genre);
                    log.info("Libro '{}' eliminado del género '{}'", updatedBook.getTitle(), genreName);
                }));

        // Géneros añadidos: están en el nuevo pero no en el original
        newGenreSet.stream()
                .filter(genreName -> !originalGenreSet.contains(genreName))
                .forEach(genreName -> updateGenreWithBook(genreName, updatedBook));
    }

    private void updateGenreWithBook(String genreName, Book book) {
        Genre genre = genreRepository.findByName(genreName)
                .orElseGet(() -> Genre.builder().name(genreName).build());

        BookSummary summary = createBookSummary(book);
        genre.getBooks().removeIf(s -> s.getBookId().equals(book.getId())); // Evitar duplicados
        genre.getBooks().add(summary);
        genreRepository.save(genre);
    }

    private BookSummary createBookSummary(Book book) {
        return BookSummary.builder()
                .bookId(book.getId())
                .title(book.getTitle())
                .coverImageUrl(book.getCoverImageUrl())
                .build();
    }

    // ========== MÉTODOS PARA MANTENER CONSISTENCIA DE DATOS DENORMALIZADOS
    // ==========

    /**
     * Actualiza los datos denormalizados (BookSummary) en favoritos de usuarios
     * cuando se actualiza un libro. Mantiene la consistencia de título e imagen.
     */
    private void updateBookSummaryInUserFavorites(Book updatedBook) {
        List<User> usersWithBookInFavorites = userRepository.findByFavoriteBooksContaining(updatedBook.getId());

        if (!usersWithBookInFavorites.isEmpty()) {
            log.info("Actualizando datos denormalizados del libro '{}' en {} usuarios",
                    updatedBook.getTitle(), usersWithBookInFavorites.size());

            usersWithBookInFavorites.forEach(user -> {
                // Buscar y actualizar el BookSummary en la lista de favoritos
                user.getFavoriteBooks().stream()
                        .filter(bookSummary -> bookSummary.getBookId().equals(updatedBook.getId()))
                        .findFirst()
                        .ifPresent(bookSummary -> {
                            bookSummary.setTitle(updatedBook.getTitle());
                            bookSummary.setCoverImageUrl(updatedBook.getCoverImageUrl());
                        });

                user.setUpdatedAt(LocalDateTime.now());
                userRepository.save(user);
            });

            log.info("Datos denormalizados actualizados exitosamente en {} usuarios", usersWithBookInFavorites.size());
        }
    }

    /**
     * Remueve un libro de favoritos de todos los usuarios cuando se elimina el
     * libro.
     * Mantiene la integridad referencial de los datos denormalizados.
     */
    private void removeBookFromAllUserFavorites(String bookId) {
        List<User> usersWithBookInFavorites = userRepository.findByFavoriteBooksContaining(bookId);

        if (!usersWithBookInFavorites.isEmpty()) {
            log.info("Removiendo libro eliminado de favoritos de {} usuarios", usersWithBookInFavorites.size());

            usersWithBookInFavorites.forEach(user -> {
                user.getFavoriteBooks().removeIf(bookSummary -> bookSummary.getBookId().equals(bookId));
                user.setUpdatedAt(LocalDateTime.now());
                userRepository.save(user);
            });

            log.info("Libro removido de favoritos de {} usuarios exitosamente", usersWithBookInFavorites.size());
        }
    }
}
