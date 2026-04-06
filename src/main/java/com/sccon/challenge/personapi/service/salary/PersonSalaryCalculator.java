package com.sccon.challenge.personapi.service.salary;

import com.sccon.challenge.personapi.message.ApiMessage;
import com.sccon.challenge.personapi.model.Person;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

@Component
public class PersonSalaryCalculator {

    private static final BigDecimal INITIAL_SALARY = new BigDecimal("1558.00");
    private static final BigDecimal ANNUAL_RATE = new BigDecimal("0.18");
    private static final BigDecimal ANNUAL_FIXED_INCREASE = new BigDecimal("500");
    private static final BigDecimal MINIMUM_WAGE = new BigDecimal("1302.00");

    private final Clock clock;

    public PersonSalaryCalculator(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock não deve esta null");
    }

    public BigDecimal calculate(Person person, String output) {
        Objects.requireNonNull(person, "person não deve esta null");
        Objects.requireNonNull(person.admissionDate(), "person.admissionDate não deve esta null");

        BigDecimal fullSalary = calculateFullSalary(person.admissionDate());

        return switch (output) {
            case "full" -> fullSalary.setScale(2, RoundingMode.CEILING);
            case "min" -> fullSalary.divide(MINIMUM_WAGE, 2, RoundingMode.CEILING);
            default -> throw new IllegalArgumentException(ApiMessage.SALARY_OUTPUT_INVALID.getMessage());
        };
    }

    private BigDecimal calculateFullSalary(LocalDate admissionDate) {
        LocalDate today = LocalDate.now(clock);
        long completeYears = ChronoUnit.YEARS.between(admissionDate, today);

        BigDecimal salary = INITIAL_SALARY;
        for (long year = 0; year < completeYears; year++) {
            salary = salary.add(salary.multiply(ANNUAL_RATE)).add(ANNUAL_FIXED_INCREASE);
        }

        return salary;
    }
}
