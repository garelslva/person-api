package com.sccon.challenge.personapi.service.salary;

import com.sccon.challenge.personapi.message.ApiMessage;
import com.sccon.challenge.personapi.model.Person;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class PersonSalaryCalculatorTest {

    private PersonSalaryCalculator calculator;

    @BeforeEach
    void setUp() {
        // Fixed at 2026-04-02
        Clock fixedClock = Clock.fixed(Instant.parse("2026-04-02T12:00:00Z"), ZoneOffset.UTC);
        calculator = new PersonSalaryCalculator(fixedClock);
    }

    @Test
    void shouldReturnInitialSalaryWithZeroCompleteYears() {
        // Admitted 2025-04-03 → less than 1 year → 0 complete years
        Person person = person(LocalDate.of(2025, 4, 3));
        BigDecimal salary = calculator.calculate(person, "full");
        assertBigDecimal("1558.00", salary);
    }

    @Test
    void shouldCalculateFullSalaryForOneCompleteYear() {
        // Admitted 2025-04-02 → exactly 1 year
        // Year 1: 1558 * 1.18 + 500 = 2338.44
        Person person = person(LocalDate.of(2025, 4, 2));
        BigDecimal salary = calculator.calculate(person, "full");
        assertBigDecimal("2338.44", salary);
    }

    @Test
    void shouldCalculateFullSalaryForTwoCompleteYears() {
        // Admitted 2024-04-02 → exactly 2 years
        // Year 1: 1558 * 1.18 + 500 = 2338.44
        // Year 2: 2338.44 * 1.18 + 500 = 3259.3592 → CEILING 2 places = 3259.36
        Person person = person(LocalDate.of(2024, 4, 2));
        BigDecimal salary = calculator.calculate(person, "full");
        assertBigDecimal("3259.36", salary);
    }

    @Test
    void shouldCalculateSalaryInMinimumWagesWithCeiling() {
        // 1 complete year: salary = 2338.44
        // min = 2338.44 / 1302.00 = 1.7960... → CEILING = 1.80
        Person person = person(LocalDate.of(2025, 4, 2));
        BigDecimal salary = calculator.calculate(person, "min");
        assertBigDecimal("1.80", salary);
    }

    @Test
    void shouldRejectUnsupportedOutput() {
        Person person = person(LocalDate.of(2025, 4, 2));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(person, "net"));
        assertEquals(ApiMessage.SALARY_OUTPUT_INVALID.getMessage(), ex.getMessage());
    }

    @Test
    void shouldMatchExampleFromRequirements() {
        // José, admitted 2020-05-10, reference date 2023-02-07 → 2 complete years
        // Using our fixed clock at 2026-04-02 with admission 2024-04-02 gives same 2-year scenario
        // Year 1: 1558 * 1.18 + 500 = 2338.44
        // Year 2: 2338.44 * 1.18 + 500 = 3259.3592 → full CEILING = 3259.36
        // min = 3259.36 / 1302.00 = 2.5033... → CEILING = 2.51
        Person person = person(LocalDate.of(2024, 4, 2));

        assertBigDecimal("3259.36", calculator.calculate(person, "full"));
        assertBigDecimal("2.51", calculator.calculate(person, "min"));
    }

    private Person person(LocalDate admissionDate) {
        return new Person(1L, "Test", LocalDate.of(1990, 5, 10), admissionDate);
    }

    private void assertBigDecimal(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                "Expected " + expected + " but got " + actual);
    }
}
