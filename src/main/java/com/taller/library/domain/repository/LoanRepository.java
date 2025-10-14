package com.taller.library.domain.repository;

import com.taller.library.domain.entity.Loan;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad Loan con consultas personalizadas útiles
 * para la gestión de préstamos.
 */
@Repository
public interface LoanRepository extends MongoRepository<Loan, String> {

	/** Busca todos los préstamos realizados por un usuario. */
	List<Loan> findByUserId(String userId);

	/** Busca préstamos activos (no devueltos aún). */
	@Query("{ 'actualReturnDate': null }")
	List<Loan> findActiveLoans();

	/** Cuenta los préstamos activos de un usuario. */
	@Query("{ 'userId': ?0, 'actualReturnDate': null }")
	long countActiveLoansByUserId(String userId);

	/** Busca préstamos por el id del libro (campo denormalizado book.bookId). */
	@Query("{ 'book.bookId': ?0 }")
	List<Loan> findByBookId(String bookId);

	/**
	 * Busca préstamos vencidos a una fecha dada (expectedReturnDate < fecha) y
	 * que aún no han sido devueltos (actualReturnDate == null).
	 */
	@Query("{ 'expectedReturnDate': { $lt: ?0 }, 'actualReturnDate': null }")
	List<Loan> findOverdueLoans(LocalDate date);

	/** Busca préstamos realizados entre dos fechas (inclusive). */
	List<Loan> findByLoanDateBetween(LocalDate start, LocalDate end);

	/** Buscar por id (se mantiene para claridad, MongoRepository ya lo provee). */
	Optional<Loan> findById(String id);

	@Query("{ 'userId': ?0 }")
	@Update("{ '$set': { 'userName': ?1 } }")
	void updateUserNameInLoans(String userId, String newUserName);
}

