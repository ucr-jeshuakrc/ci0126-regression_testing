package cr.ac.ucr.ci0126.library.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cr.ac.ucr.ci0126.library.dto.CreateLoanRequest;
import cr.ac.ucr.ci0126.library.exception.BadRequestException;
import cr.ac.ucr.ci0126.library.exception.ConflictException;
import cr.ac.ucr.ci0126.library.exception.NotFoundException;
import cr.ac.ucr.ci0126.library.model.Book;
import cr.ac.ucr.ci0126.library.model.BookStatus;
import cr.ac.ucr.ci0126.library.model.Loan;
import cr.ac.ucr.ci0126.library.repository.BookRepository;
import cr.ac.ucr.ci0126.library.repository.LoanRepository;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(
            Instant.parse("2026-05-27T12:00:00Z"),
            ZoneId.of("UTC")
    );

    @Mock
    private BookRepository bookRepository;

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private LateFeeCalculator lateFeeCalculator;

    private LoanService loanService;

    @BeforeEach
    void setUp() {
        loanService = new LoanService(bookRepository, loanRepository, lateFeeCalculator, FIXED_CLOCK);
    }

    @Test
    void createLoan_whenBookIsAvailable_createsLoanAndMarksBookBorrowed() {
        Book book = new Book("Clean Code", "Robert C. Martin", "9780132350884");
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Loan loan = loanService.createLoan(new CreateLoanRequest(1L, " Ana Mora ", 7));

        assertThat(book.getStatus()).isEqualTo(BookStatus.BORROWED);
        assertThat(loan.getBook()).isSameAs(book);
        assertThat(loan.getBorrowerName()).isEqualTo("Ana Mora");
        assertThat(loan.getBorrowedAt()).isEqualTo(LocalDate.of(2026, 5, 27));
        assertThat(loan.getDueAt()).isEqualTo(LocalDate.of(2026, 6, 3));
        assertThat(loan.isActive()).isTrue();
        verify(bookRepository).save(book);
        verify(loanRepository).save(any(Loan.class));
    }

    @Test
    void createLoan_whenLoanDaysAreMissing_usesDefaultFourteenDays() {
        Book book = new Book("Clean Code", "Robert C. Martin", "9780132350884");
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Loan loan = loanService.createLoan(new CreateLoanRequest(1L, "Ana Mora", null));

        assertThat(loan.getDueAt()).isEqualTo(LocalDate.of(2026, 6, 10));
    }

    @Test
    void createLoan_whenBookDoesNotExist_throwsNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> loanService.createLoan(new CreateLoanRequest(99L, "Ana Mora", 7)))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Book 99");

        verify(loanRepository, never()).save(any());
    }

    @Test
    void createLoan_whenBookIsAlreadyBorrowed_throwsConflict() {
        Book book = new Book("Clean Code", "Robert C. Martin", "9780132350884");
        book.markBorrowed();
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThatThrownBy(() -> loanService.createLoan(new CreateLoanRequest(1L, "Ana Mora", 7)))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already borrowed");

        verify(loanRepository, never()).save(any());
    }

    @Test
    void createLoan_whenLoanDaysAreOutOfRange_throwsBadRequest() {
        assertThatThrownBy(() -> loanService.createLoan(new CreateLoanRequest(1L, "Ana Mora", 31)))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("between 1 and 30");
    }

    @Test
    void returnLoan_whenLoanIsActive_marksLoanReturnedAndBookAvailable() {
        Book book = new Book("Clean Code", "Robert C. Martin", "9780132350884");
        book.markBorrowed();
        Loan loan = new Loan(
                book,
                "Ana Mora",
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 5, 20)
        );
        when(loanRepository.findWithBookById(10L)).thenReturn(Optional.of(loan));
        when(lateFeeCalculator.calculate(LocalDate.of(2026, 5, 20), LocalDate.of(2026, 5, 27)))
                .thenReturn(new BigDecimal("3500.00"));
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Loan returned = loanService.returnLoan(10L);

        assertThat(returned.isActive()).isFalse();
        assertThat(returned.getReturnedAt()).isEqualTo(LocalDate.of(2026, 5, 27));
        assertThat(returned.getLateFee()).isEqualByComparingTo(new BigDecimal("3500.00"));
        assertThat(book.getStatus()).isEqualTo(BookStatus.AVAILABLE);
        verify(bookRepository).save(book);
        verify(loanRepository).save(loan);
    }

    @Test
    void returnLoan_whenLoanDoesNotExist_throwsNotFound() {
        when(loanRepository.findWithBookById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> loanService.returnLoan(10L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Loan 10");
    }

    @Test
    void returnLoan_whenLoanWasAlreadyReturned_throwsConflict() {
        Book book = new Book("Clean Code", "Robert C. Martin", "9780132350884");
        Loan loan = new Loan(
                book,
                "Ana Mora",
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 5, 20)
        );
        loan.markReturned(LocalDate.of(2026, 5, 25), BigDecimal.ZERO);
        when(loanRepository.findWithBookById(10L)).thenReturn(Optional.of(loan));

        assertThatThrownBy(() -> loanService.returnLoan(10L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already been returned");

        verify(loanRepository, never()).save(any());
    }
}
