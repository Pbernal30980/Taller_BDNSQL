package com.taller.library.domain.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.taller.library.domain.entity.Author;

import java.util.Optional;

public interface AuthorRepository extends MongoRepository<Author, String> {

    /**
     * Busca un autor por su nombre.
     * @param name Nombre del autor.
     * @return Un Optional que contiene al autor si se encuentra.
     */
    Optional<Author> findByName(String name);

}
