package cr.ac.ucr.ci0126.library.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import cr.ac.ucr.ci0126.library.model.Loan;

public record LoanResponse(
        Long id,
        Long bookId,
        String bookTitle,
        String borrowerName,
        LocalDate borrowedAt,
        LocalDate dueAt,
        LocalDate returnedAt,
        BigDecimal lateFee,
        boolean active
) {

    public static LoanResponse from(Loan loan) {
        return new LoanResponse(
                loan.getId(),
                loan.getBook().getId(),
                loan.getBook().getTitle(),
                loan.getBorrowerName(),
                loan.getBorrowedAt(),
                loan.getDueAt(),
                loan.getReturnedAt(),
                loan.getLateFee(),
                loan.isActive()
        );
    }
}
