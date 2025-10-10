package com.taller.library.controllers.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Solicitud para crear un préstamo")
public class LoanRequest {

    @NotBlank(message = "El id del libro es obligatorio")
    @Schema(description = "ID del libro a prestar", example = "60c72b2f9b1d8c001f8e4a3c", required = true)
    private String bookId;

    @NotBlank(message = "El id del usuario es obligatorio")
    @Schema(description = "ID del usuario que toma el préstamo", example = "user-123", required = true)
    private String userId;

    @NotBlank(message = "El nombre del usuario es obligatorio")
    @Schema(description = "Nombre del usuario (dato denormalizado)", example = "Juan Pérez", required = true)
    private String userName;

    @Schema(description = "Días del préstamo (opcional, por defecto 14)", example = "14")
    private Integer days;
}
