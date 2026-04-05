package com.sccon.challenge.personapi.model;

import java.time.LocalDate;

public record Person(
        Long id,
        String name,
        LocalDate birthDate,
        LocalDate admissionDate
) {
}
