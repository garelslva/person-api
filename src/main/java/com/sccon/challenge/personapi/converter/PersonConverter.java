package com.sccon.challenge.personapi.converter;

import com.sccon.challenge.personapi.dto.PersonAgeResponse;
import com.sccon.challenge.personapi.dto.PersonCreateRequest;
import com.sccon.challenge.personapi.dto.PersonResponse;
import com.sccon.challenge.personapi.dto.PersonSalaryResponse;
import com.sccon.challenge.personapi.dto.PersonUpdateRequest;
import com.sccon.challenge.personapi.model.Person;

import java.math.BigDecimal;

public final class PersonConverter {

    private PersonConverter() {
    }

    public static Person toModel(PersonCreateRequest request) {
        return new Person(
                request.id(),
                request.name().trim(),
                request.birthDate(),
                request.admissionDate()
        );
    }

    public static Person toModel(Long id, PersonUpdateRequest request) {
        return new Person(
                id,
                request.name().trim(),
                request.birthDate(),
                request.admissionDate()
        );
    }

    public static PersonResponse toResponse(Person person) {
        return new PersonResponse(
                person.id(),
                person.name(),
                person.birthDate(),
                person.admissionDate()
        );
    }

    public static PersonAgeResponse toAgeResponse(Long id, String output, Long value) {
        return new PersonAgeResponse(id, output, value);
    }

    public static PersonSalaryResponse toSalaryResponse(Long id, String output, BigDecimal value) {
        return new PersonSalaryResponse(id, output, value);
    }
}
