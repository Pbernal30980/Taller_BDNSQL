package com.taller.library.application;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taller.library.domain.entity.Genre;
import com.taller.library.domain.repository.GenreRepository;
import com.taller.library.exception.GenreNotFoundException;

@Service
@RequiredArgsConstructor
public class GenreService {

    private final GenreRepository genreRepository;

    @Transactional
    public Genre updateGenreDescription(String name, String description) {
        Genre genre = genreRepository.findByName(name)
                .orElseThrow(() -> new GenreNotFoundException("Género no encontrado: " + name));
        
        genre.setDescription(description);
        return genreRepository.save(genre);
    }
}
