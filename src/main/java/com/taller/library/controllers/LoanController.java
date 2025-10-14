package com.taller.library.controllers;

import com.taller.library.application.LoanService;
import com.taller.library.controllers.request.LoanRequest;
import com.taller.library.controllers.response.LoanResponse;
import com.taller.library.domain.entity.Loan;
import com.taller.library.domain.repository.LoanRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Validated
@RestController
@RequestMapping("/api/v1/loans")
@Tag(name = "Préstamos", description = "API para la gestión de préstamos")
@RequiredArgsConstructor
public class LoanController {

	private final LoanService loanService;
	private final LoanRepository loanRepository; // keep for low-level ops if needed elsewhere

	@PostMapping
	@Operation(summary = "Registrar un nuevo préstamo")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Préstamo creado exitosamente"),
			@ApiResponse(responseCode = "400", description = "Datos inválidos"),
			@ApiResponse(responseCode = "404", description = "Libro no encontrado"),
			@ApiResponse(responseCode = "409", description = "El libro ya está prestado")
	})
	public ResponseEntity<LoanResponse> createLoan(@Valid @RequestBody LoanRequest request) {
		int days = request.getDays() != null ? request.getDays() : 0;
		Loan loan = loanService.createLoan(request.getBookId(), request.getUserId(), request.getUserName(), days);
		return new ResponseEntity<>(mapToResponse(loan), HttpStatus.CREATED);
	}

	@PostMapping("/{id}/return")
	@Operation(summary = "Registrar la devolución de un préstamo")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Préstamo devuelto exitosamente"),
			@ApiResponse(responseCode = "404", description = "Préstamo no encontrado")
	})
	public ResponseEntity<LoanResponse> returnLoan(@PathVariable String id) {
		Loan loan = loanService.returnLoan(id);
		return ResponseEntity.ok(mapToResponse(loan));
	}

	@GetMapping("/user/{userId}")
	@Operation(summary = "Listar préstamos por usuario y estado")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Lista obtenida"),
			@ApiResponse(responseCode = "404", description = "No se encontraron préstamos")
	})
	public ResponseEntity<List<LoanResponse>> getLoansByUser(
			@PathVariable String userId,
			@RequestParam(name = "status", required = false) String status) {

	List<Loan> loans = loanService.getLoansByUser(userId);
	List<Loan> filtered = filterByStatus(loans, status);

		if (filtered.isEmpty()) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(filtered.stream().map(this::mapToResponse).collect(Collectors.toList()));
	}

	@GetMapping
	@Operation(summary = "Listar préstamos por estado (global)")
	public ResponseEntity<List<LoanResponse>> getLoansByStatus(@RequestParam(name = "status", required = false) String status) {
		List<Loan> loans;
		if (status == null) {
			loans = loanRepository.findAll();
		} else if (status.equalsIgnoreCase("active")) {
			loans = loanService.getActiveLoans();
		} else if (status.equalsIgnoreCase("returned") || status.equalsIgnoreCase("devuelto")) {
			loans = loanRepository.findAll().stream().filter(l -> l.getActualReturnDate() != null).collect(Collectors.toList());
		} else {
			loans = loanRepository.findAll();
		}

		if (loans.isEmpty()) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(loans.stream().map(this::mapToResponse).collect(Collectors.toList()));
	}

	private List<Loan> filterByStatus(List<Loan> loans, String status) {
		if (status == null) return loans;
		if (status.equalsIgnoreCase("active")) {
			return loans.stream().filter(l -> l.getActualReturnDate() == null).collect(Collectors.toList());
		} else if (status.equalsIgnoreCase("returned") || status.equalsIgnoreCase("devuelto")) {
			return loans.stream().filter(l -> l.getActualReturnDate() != null).collect(Collectors.toList());
		}
		return loans;
	}

	private LoanResponse mapToResponse(Loan loan) {
		return LoanResponse.builder()
				.id(loan.getId())
				.loanDate(loan.getLoanDate())
				.expectedReturnDate(loan.getExpectedReturnDate())
				.actualReturnDate(loan.getActualReturnDate())
				.book(loan.getBook())
				.userId(loan.getUserId())
				.userName(loan.getUserName())
				.createdAt(loan.getCreatedAt())
				.updatedAt(loan.getUpdatedAt())
				.build();
	}
}

