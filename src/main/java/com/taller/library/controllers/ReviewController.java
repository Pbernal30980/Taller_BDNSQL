package com.taller.library.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/reviews")
@Tag(name = "Reseñas", description = "API para la gestión de reseñas de libros")
@RequiredArgsConstructor
public class ReviewController {
    
}
