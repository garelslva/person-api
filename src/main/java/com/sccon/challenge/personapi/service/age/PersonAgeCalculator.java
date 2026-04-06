package com.sccon.challenge.personapi.service.age;

import com.sccon.challenge.personapi.message.ApiMessage;
import com.sccon.challenge.personapi.model.Person;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

@Component
public class PersonAgeCalculator {

    private final Clock clock;

    public PersonAgeCalculator(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock não deve esta null");
    }

    public Long calculate(Person person, String output) {
        Objects.requireNonNull(person, "person não deve esta null");
        Objects.requireNonNull(person.birthDate(), "person.birthDate não deve esta null");

        LocalDate birthDate = person.birthDate();
        LocalDate today = LocalDate.now(clock);

        return switch (output) {
            case "days" -> ChronoUnit.DAYS.between(birthDate, today);
            case "months" -> ChronoUnit.MONTHS.between(birthDate, today);
            case "years" -> ChronoUnit.YEARS.between(birthDate, today);
            default -> throw new IllegalArgumentException(ApiMessage.AGE_OUTPUT_INVALID.getMessage());
        };
    }
}
