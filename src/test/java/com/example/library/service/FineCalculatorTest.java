package com.example.library.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FineCalculatorTest {

    private final FineCalculator fineCalculator = new FineCalculator();

    @Test
    void calculateNoFine_whenReturnedOnTime() {
        LocalDate dueOn = LocalDate.of(2023, 1, 1);
        LocalDate returnedOn = LocalDate.of(2023, 1, 1);
        BigDecimal expected = BigDecimal.ZERO;

        BigDecimal fine = fineCalculator.calculate(dueOn, returnedOn);

        assertEquals(expected, fine);
    }

    @Test
    void calculateDailyFee() {
        LocalDate dueOn = LocalDate.of(2023, 1, 1);
        LocalDate returnedOn = LocalDate.of(2023, 1, 3);
        BigDecimal expected = new BigDecimal("0.50");

        BigDecimal fine = fineCalculator.calculate(dueOn, returnedOn);

        assertEquals(expected, fine);
    }

    @Test
    void calculateCapAtMaxFee() {
        LocalDate dueOn = LocalDate.of(2023, 1, 1);
        LocalDate returnedOn = LocalDate.of(2023, 1, 50);
        BigDecimal expected = new BigDecimal("10.00");

        BigDecimal fine = fineCalculator.calculate(dueOn, returnedOn);

        assertEquals(expected, fine);
    }
}