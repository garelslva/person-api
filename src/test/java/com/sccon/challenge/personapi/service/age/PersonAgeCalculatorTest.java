package com.sccon.challenge.personapi.service.age;

import com.sccon.challenge.personapi.message.ApiMessage;
import com.sccon.challenge.personapi.model.Person;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class PersonAgeCalculatorTest {

    private PersonAgeCalculator calculator;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(Instant.parse("2026-04-02T12:00:00Z"), ZoneOffset.UTC);
        calculator = new PersonAgeCalculator(fixedClock);
    }

    @Test
    void shouldCalculateAgeInYears() {
        Person person = person(LocalDate.of(1990, 5, 10));
        assertEquals(35L, calculator.calculate(person, "years"));
    }

    @Test
    void shouldCalculateAgeInMonths() {
        Person person = person(LocalDate.of(2024, 1, 15));
        assertEquals(26L, calculator.calculate(person, "months"));
    }

    @Test
    void shouldCalculateAgeInDays() {
        Person person = person(LocalDate.of(2026, 3, 28));
        assertEquals(5L, calculator.calculate(person, "days"));
    }

    @Test
    void shouldRejectUnsupportedOutput() {
        Person person = person(LocalDate.of(1990, 5, 10));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(person, "weeks"));
        assertEquals(ApiMessage.AGE_OUTPUT_INVALID.getMessage(), ex.getMessage());
    }

    @Test
    void shouldReturnZeroDaysForToday() {
        Person person = person(LocalDate.of(2026, 4, 2));
        assertEquals(0L, calculator.calculate(person, "days"));
    }

    private Person person(LocalDate birthDate) {
        return new Person(1L, "Test", birthDate, LocalDate.of(2020, 1, 15));
    }
}
