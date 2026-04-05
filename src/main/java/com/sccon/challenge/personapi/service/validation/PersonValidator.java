package com.sccon.challenge.personapi.service.validation;

import com.sccon.challenge.personapi.exception.ValidationException;
import com.sccon.challenge.personapi.message.ApiMessage;
import com.sccon.challenge.personapi.model.Person;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Set;

@Component
public class PersonValidator {

    private static final Set<String> ALLOWED_PATCH_FIELDS = Set.of("name", "birthDate", "admissionDate");

    private final Clock clock;

    public PersonValidator(Clock clock) {
        this.clock = clock;
    }

    public void validateForCreate(Person person) {
        validatePersonState(person);
    }

    public void validateForUpdate(Person person) {
        validatePersonState(person);
    }

    public void validatePatchCommand(String field, String value) {
        if (field == null || field.isBlank()) {
            throw new ValidationException(ApiMessage.PATCH_FIELD_INVALID.getMessage());
        }

        if (!ALLOWED_PATCH_FIELDS.contains(field)) {
            throw new ValidationException(ApiMessage.PATCH_FIELD_INVALID.getMessage());
        }

        if (value == null || value.isEmpty()) {
            throw new ValidationException(ApiMessage.PATCH_VALUE_INVALID.getMessage());
        }

        switch (field) {
            case "name" -> validatePatchName(value);
            case "birthDate", "admissionDate" -> validatePatchDate(value);
        }
    }

    public void validateState(Person person) {
        validatePersonState(person);
    }

    private void validatePersonState(Person person) {
        if (person == null) {
            throw new ValidationException(ApiMessage.REQUEST_MUST_NOT_BE_NULL.getMessage());
        }

        validateName(person.name());
        validateBirthDate(person.birthDate());
        validateAdmissionDate(person.birthDate(), person.admissionDate());
    }

    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException(ApiMessage.NAME_REQUIRED.getMessage());
        }
    }

    private void validateBirthDate(LocalDate birthDate) {
        if (birthDate == null) {
            throw new ValidationException(ApiMessage.BIRTH_DATE_REQUIRED.getMessage());
        }
        if (birthDate.isAfter(today())) {
            throw new ValidationException(ApiMessage.BIRTH_DATE_MUST_NOT_BE_FUTURE.getMessage());
        }
    }

    private void validateAdmissionDate(LocalDate birthDate, LocalDate admissionDate) {
        if (admissionDate == null) {
            throw new ValidationException(ApiMessage.ADMISSION_DATE_REQUIRED.getMessage());
        }
        if (admissionDate.isAfter(today())) {
            throw new ValidationException(ApiMessage.ADMISSION_DATE_MUST_NOT_BE_FUTURE.getMessage());
        }
        if (birthDate != null && admissionDate.isBefore(birthDate)) {
            throw new ValidationException(ApiMessage.ADMISSION_DATE_BEFORE_BIRTH_DATE.getMessage());
        }
    }

    private void validatePatchName(String value) {
        if (value.trim().isEmpty()) {
            throw new ValidationException(ApiMessage.PATCH_NAME_MUST_NOT_BE_BLANK.getMessage());
        }
    }

    private void validatePatchDate(String value) {
        try {
            LocalDate date = LocalDate.parse(value);
            if (date.isAfter(today())) {
                throw new ValidationException(ApiMessage.PATCH_DATE_MUST_NOT_BE_FUTURE.getMessage());
            }
        } catch (DateTimeParseException e) {
            throw new ValidationException(ApiMessage.PATCH_DATE_INVALID_FORMAT.getMessage());
        }
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
