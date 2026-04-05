package com.sccon.challenge.personapi.service.validation;

import com.sccon.challenge.personapi.exception.ValidationException;
import com.sccon.challenge.personapi.message.ApiMessage;
import com.sccon.challenge.personapi.model.Person;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class PersonValidatorTest {

    private PersonValidator validator;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(Instant.parse("2026-04-02T12:00:00Z"), ZoneOffset.UTC);
        validator = new PersonValidator(fixedClock);
    }

    // === validateForCreate ===

    @Test
    void shouldAcceptValidPersonForCreate() {
        Person person = new Person(null, "Maria", LocalDate.of(1990, 5, 10), LocalDate.of(2020, 1, 15));
        assertDoesNotThrow(() -> validator.validateForCreate(person));
    }

    @Test
    void shouldRejectNullPerson() {
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validateForCreate(null));
        assertEquals(ApiMessage.REQUEST_MUST_NOT_BE_NULL.getMessage(), ex.getMessage());
    }

    @Test
    void shouldRejectNullName() {
        Person person = new Person(null, null, LocalDate.of(1990, 5, 10), LocalDate.of(2020, 1, 15));
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validateForCreate(person));
        assertEquals(ApiMessage.NAME_REQUIRED.getMessage(), ex.getMessage());
    }

    @Test
    void shouldRejectBlankName() {
        Person person = new Person(null, "   ", LocalDate.of(1990, 5, 10), LocalDate.of(2020, 1, 15));
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validateForCreate(person));
        assertEquals(ApiMessage.NAME_REQUIRED.getMessage(), ex.getMessage());
    }

    @Test
    void shouldRejectNullBirthDate() {
        Person person = new Person(null, "Maria", null, LocalDate.of(2020, 1, 15));
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validateForCreate(person));
        assertEquals(ApiMessage.BIRTH_DATE_REQUIRED.getMessage(), ex.getMessage());
    }

    @Test
    void shouldRejectFutureBirthDate() {
        Person person = new Person(null, "Maria", LocalDate.of(2027, 1, 1), LocalDate.of(2020, 1, 15));
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validateForCreate(person));
        assertEquals(ApiMessage.BIRTH_DATE_MUST_NOT_BE_FUTURE.getMessage(), ex.getMessage());
    }

    @Test
    void shouldRejectNullAdmissionDate() {
        Person person = new Person(null, "Maria", LocalDate.of(1990, 5, 10), null);
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validateForCreate(person));
        assertEquals(ApiMessage.ADMISSION_DATE_REQUIRED.getMessage(), ex.getMessage());
    }

    @Test
    void shouldRejectFutureAdmissionDate() {
        Person person = new Person(null, "Maria", LocalDate.of(1990, 5, 10), LocalDate.of(2027, 1, 1));
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validateForCreate(person));
        assertEquals(ApiMessage.ADMISSION_DATE_MUST_NOT_BE_FUTURE.getMessage(), ex.getMessage());
    }

    @Test
    void shouldRejectAdmissionBeforeBirth() {
        Person person = new Person(null, "Maria", LocalDate.of(1990, 5, 10), LocalDate.of(1989, 1, 1));
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validateForCreate(person));
        assertEquals(ApiMessage.ADMISSION_DATE_BEFORE_BIRTH_DATE.getMessage(), ex.getMessage());
    }

    // === validatePatchCommand ===

    @Test
    void shouldAcceptValidPatchName() {
        assertDoesNotThrow(() -> validator.validatePatchCommand("name", "New Name"));
    }

    @Test
    void shouldAcceptValidPatchBirthDate() {
        assertDoesNotThrow(() -> validator.validatePatchCommand("birthDate", "1995-03-15"));
    }

    @Test
    void shouldAcceptValidPatchAdmissionDate() {
        assertDoesNotThrow(() -> validator.validatePatchCommand("admissionDate", "2020-06-01"));
    }

    @Test
    void shouldRejectPatchWithInvalidField() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> validator.validatePatchCommand("id", "99"));
        assertEquals(ApiMessage.PATCH_FIELD_INVALID.getMessage(), ex.getMessage());
    }

    @Test
    void shouldRejectPatchWithUnknownField() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> validator.validatePatchCommand("unknown", "value"));
        assertEquals(ApiMessage.PATCH_FIELD_INVALID.getMessage(), ex.getMessage());
    }

    @Test
    void shouldRejectPatchWithBlankName() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> validator.validatePatchCommand("name", "   "));
        assertEquals(ApiMessage.PATCH_NAME_MUST_NOT_BE_BLANK.getMessage(), ex.getMessage());
    }

    @Test
    void shouldRejectPatchWithInvalidDateFormat() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> validator.validatePatchCommand("birthDate", "not-a-date"));
        assertEquals(ApiMessage.PATCH_DATE_INVALID_FORMAT.getMessage(), ex.getMessage());
    }

    @Test
    void shouldRejectPatchWithFutureDate() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> validator.validatePatchCommand("birthDate", "2027-01-01"));
        assertEquals(ApiMessage.PATCH_DATE_MUST_NOT_BE_FUTURE.getMessage(), ex.getMessage());
    }

    // === validateState ===

    @Test
    void shouldAcceptValidState() {
        Person person = new Person(1L, "Maria", LocalDate.of(1990, 5, 10), LocalDate.of(2020, 1, 15));
        assertDoesNotThrow(() -> validator.validateState(person));
    }

    @Test
    void shouldRejectInvalidStateWithAdmissionBeforeBirth() {
        Person person = new Person(1L, "Maria", LocalDate.of(1990, 5, 10), LocalDate.of(1989, 1, 1));
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validateState(person));
        assertEquals(ApiMessage.ADMISSION_DATE_BEFORE_BIRTH_DATE.getMessage(), ex.getMessage());
    }
}
