package cr.ac.ucr.ci0126.library.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateLoanRequest(
        @NotNull Long bookId,
        @NotBlank String borrowerName,
        @Min(1) @Max(30) Integer loanDays
) {
}
