package com.taller.library.application;

import com.taller.library.domain.entity.Book;
import com.taller.library.domain.entity.Loan;
import com.taller.library.domain.model.BookSummary;
import com.taller.library.domain.repository.BookRepository;
import com.taller.library.domain.repository.LoanRepository;
import com.taller.library.exception.BookNotFoundException;
import com.taller.library.exception.LoanAlreadyExistsException;
import com.taller.library.exception.LoanNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanService {

	private final LoanRepository loanRepository;
	private final BookRepository bookRepository;

	private static final int DEFAULT_LOAN_DAYS = 14;

	/**
	 * Registra un nuevo préstamo.
	 * @param bookId id del libro a prestar
	 * @param userId id del usuario que toma el préstamo
	 * @param userName nombre del usuario (denormalizado)
	 * @param days cantidad de días para la devolución esperada (si 0 usa DEFAULT_LOAN_DAYS)
	 * @return Loan creado
	 */
	@Transactional
	public Loan createLoan(String bookId, String userId, String userName, int days) {
		// Verificar que el libro existe
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new BookNotFoundException("Libro no encontrado con ID: " + bookId));

		// Verificar que no haya un préstamo activo para ese libro
		List<Loan> existing = loanRepository.findByBookId(bookId);
		boolean hasActive = existing.stream().anyMatch(l -> l.getActualReturnDate() == null);
		if (hasActive) {
			throw new LoanAlreadyExistsException("El libro con ID " + bookId + " ya está prestado actualmente.");
		}

		LocalDate today = LocalDate.now();
		int useDays = days > 0 ? days : DEFAULT_LOAN_DAYS;

		Loan loan = Loan.builder()
				.loanDate(today)
				.expectedReturnDate(today.plusDays(useDays))
				.actualReturnDate(null)
				.book(createBookSummary(book))
				.userId(userId)
				.userName(userName)
				.createdAt(LocalDateTime.now())
				.updatedAt(LocalDateTime.now())
				.build();

		Loan saved = loanRepository.save(loan);
		log.info("Préstamo creado: id={}, bookId={}, userId={}", saved.getId(), bookId, userId);
		return saved;
	}

	/**
	 * Registra la devolución de un préstamo existente.
	 * @param loanId id del préstamo a devolver
	 * @return Loan actualizado
	 */
	@Transactional
	public Loan returnLoan(String loanId) {
		Loan loan = loanRepository.findById(loanId)
				.orElseThrow(() -> new LoanNotFoundException("Préstamo no encontrado con ID: " + loanId));

		if (loan.getActualReturnDate() != null) {
			// Ya fue devuelto, simplemente retornar
			return loan;
		}

		loan.setActualReturnDate(LocalDate.now());
		loan.setUpdatedAt(LocalDateTime.now());

		Loan updated = loanRepository.save(loan);
		log.info("Préstamo devuelto: id={}, bookId={}, userId={}", updated.getId(), updated.getBook().getBookId(), updated.getUserId());
		return updated;
	}

	private BookSummary createBookSummary(Book book) {
		return BookSummary.builder()
				.bookId(book.getId())
				.title(book.getTitle())
				.coverImageUrl(book.getCoverImageUrl())
				.build();
	}
}

