package com.taller.library.domain.entity;

import com.taller.library.domain.model.BookSummary;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "loans")
@Schema(description = "Entidad que representa un préstamo de un libro, con datos denormalizados para consultas eficientes")
public class Loan {

	@Id
	private String id;

	@NotNull(message = "La fecha de préstamo es obligatoria")
	@Schema(description = "Fecha en que se realizó el préstamo", example = "2025-10-10")
	private LocalDate loanDate;

	@NotNull(message = "La fecha de devolución esperada es obligatoria")
	@Schema(description = "Fecha esperada de devolución del libro", example = "2025-10-24")
	private LocalDate expectedReturnDate;

	@Schema(description = "Fecha real de devolución del libro (nula si aún no ha sido devuelto)", example = "2025-10-22")
	private LocalDate actualReturnDate;

	@NotNull(message = "Se debe incluir información del libro prestado")
	@Schema(description = "Resumen denormalizado del libro prestado")
	private BookSummary book;

	@Indexed
	@NotBlank(message = "El id del usuario que toma el préstamo es obligatorio")
	@Schema(description = "ID del usuario que toma el préstamo", example = "614c1b2f9b1d8c001f8e4a3c")
	private String userId;

	@Schema(description = "Nombre del usuario (dato denormalizado para mostrar en listados)", example = "Juan Pérez")
	private String userName;

	@CreatedDate
	private LocalDateTime createdAt;

	@LastModifiedDate
	private LocalDateTime updatedAt;
}

