package com.taller.library.controllers.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateGenreRequest {
    @NotBlank(message = "La descripción no puede estar vacía")
    private String description;
}
