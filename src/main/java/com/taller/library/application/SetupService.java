package com.taller.library.application;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taller.library.controllers.request.BookRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SetupService {

    private final BookService bookService;
    private final ResourceLoader resourceLoader;
    private final ObjectMapper objectMapper;

    public void populateDatabase() {
        try {
            log.info("Iniciando el proceso de poblado de la base de datos...");

            Resource resource = resourceLoader.getResource("classpath:data/books.json");
            InputStream inputStream = resource.getInputStream();

            List<BookRequest> bookRequests = objectMapper.readValue(inputStream, new TypeReference<List<BookRequest>>() {});

            log.info("Se encontraron {} libros para cargar.", bookRequests.size());

            bookRequests.forEach(request -> {
                try {
                    bookService.createBook(request);
                    log.info("Libro '{}' creado exitosamente.", request.getTitle());
                } catch (Exception e) {
                    log.warn("No se pudo crear el libro '{}': {}", request.getTitle(), e.getMessage());
                }
            });

            log.info("Proceso de poblado de la base de datos completado.");

        } catch (IOException e) {
            log.error("Error al leer el archivo de datos de libros: {}", e.getMessage(), e);
            throw new RuntimeException("No se pudo leer el archivo 'books.json'", e);
        }
    }
}
