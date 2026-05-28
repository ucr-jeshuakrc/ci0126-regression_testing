package cr.ac.ucr.ci0126.library.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import cr.ac.ucr.ci0126.library.model.Loan;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    @EntityGraph(attributePaths = "book")
    Optional<Loan> findWithBookById(Long id);
}
