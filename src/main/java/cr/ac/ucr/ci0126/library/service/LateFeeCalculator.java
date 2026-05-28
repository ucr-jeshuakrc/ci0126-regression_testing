package cr.ac.ucr.ci0126.library.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Component;

@Component
public class LateFeeCalculator {

    private static final BigDecimal DAILY_FEE = new BigDecimal("500.00");
    private static final BigDecimal MAX_FEE = new BigDecimal("10000.00");

    public BigDecimal calculate(LocalDate dueAt, LocalDate returnedAt) {
        if (!returnedAt.isAfter(dueAt)) {
            return BigDecimal.ZERO;
        }

        long daysLate = ChronoUnit.DAYS.between(dueAt, returnedAt);
        BigDecimal fee = DAILY_FEE.multiply(BigDecimal.valueOf(daysLate));
        return fee.min(MAX_FEE);
    }
}
