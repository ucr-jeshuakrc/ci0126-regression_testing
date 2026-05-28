package cr.ac.ucr.ci0126.library.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class LateFeeCalculatorTest {

    private final LateFeeCalculator calculator = new LateFeeCalculator();

    @Test
    void calculate_whenReturnedOnTime_returnsZero() {
        BigDecimal fee = calculator.calculate(
                LocalDate.of(2026, 5, 20),
                LocalDate.of(2026, 5, 20)
        );

        assertThat(fee).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void calculate_whenReturnedThreeDaysLate_returnsDailyFeeForEachDay() {
        BigDecimal fee = calculator.calculate(
                LocalDate.of(2026, 5, 20),
                LocalDate.of(2026, 5, 23)
        );

        assertThat(fee).isEqualByComparingTo(new BigDecimal("1500.00"));
    }

    @Test
    void calculate_whenReturnedVeryLate_appliesMaxFeeCap() {
        BigDecimal fee = calculator.calculate(
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 6, 1)
        );

        assertThat(fee).isEqualByComparingTo(new BigDecimal("10000.00"));
    }
}
