package com.taller.library.application;

import com.taller.library.domain.entity.Book;
import com.taller.library.domain.entity.Loan;
import com.taller.library.domain.model.BookSummary;
import com.taller.library.domain.repository.BookRepository;
import com.taller.library.domain.repository.LoanRepository;
import com.taller.library.exception.BookNotFoundException;
import com.taller.library.exception.LoanAlreadyExistsException;
import com.taller.library.exception.LoanNotFoundException;
import com.taller.library.controllers.response.UserResponse;
import com.taller.library.application.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanService {

	private final LoanRepository loanRepository;
	private final BookRepository bookRepository;
	private final UserService userService;

	private static final int DEFAULT_LOAN_DAYS = 14;

	@Transactional
	@CacheEvict(value = {"loans", "loansByUser", "activeLoans", "loansById"}, allEntries = true)
	public Loan createLoan(String bookId, String userId, String userName, int days) {
		// Verificar que el libro existe
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new BookNotFoundException("Libro no encontrado con ID: " + bookId));

		// Verificar usuario y obtener datos canónicos
		UserResponse user = userService.getUserById(userId);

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
				.userName(user.getFullName() != null ? user.getFullName() : user.getUsername())
				.createdAt(LocalDateTime.now())
				.updatedAt(LocalDateTime.now())
				.build();

		Loan saved = loanRepository.save(loan);
		log.info("Préstamo creado: id={}, bookId={}, userId={}", saved.getId(), bookId, userId);
		return saved;
	}

	@Transactional
	@CacheEvict(value = {"loans", "loansByUser", "activeLoans", "loansById"}, allEntries = true)
	public Loan returnLoan(String loanId) {
		Loan loan = loanRepository.findById(loanId)
				.orElseThrow(() -> new LoanNotFoundException("Préstamo no encontrado con ID: " + loanId));

		if (loan.getActualReturnDate() != null) {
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

	@Cacheable(value = "loansById", key = "#id")
	public Loan getLoanById(String id) {
		return loanRepository.findById(id).orElse(null);
	}

	@Cacheable(value = "loansByUser", key = "#userId")
	public List<Loan> getLoansByUser(String userId) {
		return loanRepository.findByUserId(userId);
	}

	@Cacheable(value = "activeLoans")
	public List<Loan> getActiveLoans() {
		return loanRepository.findActiveLoans();
	}
}

