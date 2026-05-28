package cr.ac.ucr.ci0126.library.service;

import java.time.Clock;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import cr.ac.ucr.ci0126.library.dto.CreateLoanRequest;
import cr.ac.ucr.ci0126.library.exception.BadRequestException;
import cr.ac.ucr.ci0126.library.exception.ConflictException;
import cr.ac.ucr.ci0126.library.exception.NotFoundException;
import cr.ac.ucr.ci0126.library.model.Book;
import cr.ac.ucr.ci0126.library.model.Loan;
import cr.ac.ucr.ci0126.library.repository.BookRepository;
import cr.ac.ucr.ci0126.library.repository.LoanRepository;

@Service
public class LoanService {

    private static final int DEFAULT_LOAN_DAYS = 14;

    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;
    private final LateFeeCalculator lateFeeCalculator;
    private final Clock clock;

    public LoanService(
            BookRepository bookRepository,
            LoanRepository loanRepository,
            LateFeeCalculator lateFeeCalculator,
            Clock clock
    ) {
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
        this.lateFeeCalculator = lateFeeCalculator;
        this.clock = clock;
    }

    @Transactional
    public Loan createLoan(CreateLoanRequest request) {
        String borrowerName = cleanRequired(request.borrowerName(), "borrowerName");
        int loanDays = request.loanDays() == null ? DEFAULT_LOAN_DAYS : request.loanDays();
        if (loanDays < 1 || loanDays > 30) {
            throw new BadRequestException("loanDays must be between 1 and 30");
        }

        Book book = bookRepository.findById(request.bookId())
                .orElseThrow(() -> new NotFoundException("Book " + request.bookId() + " was not found"));

        if (!book.isAvailable()) {
            throw new ConflictException("Book " + request.bookId() + " is already borrowed");
        }

        LocalDate borrowedAt = LocalDate.now(clock);
        book.markBorrowed();
        bookRepository.save(book);

        Loan loan = new Loan(book, borrowerName, borrowedAt, borrowedAt.plusDays(loanDays));
        return loanRepository.save(loan);
    }

    @Transactional(readOnly = true)
    public Loan getLoan(Long id) {
        return loanRepository.findWithBookById(id)
                .orElseThrow(() -> new NotFoundException("Loan " + id + " was not found"));
    }

    @Transactional
    public Loan returnLoan(Long id) {
        Loan loan = loanRepository.findWithBookById(id)
                .orElseThrow(() -> new NotFoundException("Loan " + id + " was not found"));

        if (!loan.isActive()) {
            throw new ConflictException("Loan " + id + " has already been returned");
        }

        LocalDate returnedAt = LocalDate.now(clock);
        loan.markReturned(returnedAt, lateFeeCalculator.calculate(loan.getDueAt(), returnedAt));
        loan.getBook().markAvailable();

        bookRepository.save(loan.getBook());
        return loanRepository.save(loan);
    }

    private String cleanRequired(String value, String fieldName) {
        if (!StringUtils.hasText(value)) {
            throw new BadRequestException(fieldName + " is required");
        }
        return value.trim();
    }
}
