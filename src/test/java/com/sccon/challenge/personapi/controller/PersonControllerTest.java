package com.sccon.challenge.personapi.controller;

import com.sccon.challenge.personapi.exception.ConflictException;
import com.sccon.challenge.personapi.exception.GlobalExceptionHandler;
import com.sccon.challenge.personapi.exception.NotFoundException;
import com.sccon.challenge.personapi.exception.ValidationException;
import com.sccon.challenge.personapi.message.ApiMessage;
import com.sccon.challenge.personapi.model.Person;
import com.sccon.challenge.personapi.service.PersonService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PersonController.class)
class PersonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PersonService personService;

    // === LIST ALL ===

    @Test
    void shouldListAllPersons() throws Exception {
        given(personService.listAll()).willReturn(List.of(
                person(1L, "Ana"), person(2L, "Bruno")));

        mockMvc.perform(get("/person"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Ana"))
                .andExpect(jsonPath("$[1].name").value("Bruno"))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].birthDate").value("1990-05-10"))
                .andExpect(jsonPath("$[0].admissionDate").value("2020-01-15"));
    }

    @Test
    void shouldReturnEmptyList() throws Exception {
        given(personService.listAll()).willReturn(List.of());

        mockMvc.perform(get("/person"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    // === GET BY ID ===

    @Test
    void shouldGetPersonById() throws Exception {
        given(personService.getById(1L)).willReturn(person(1L, "Ana"));

        mockMvc.perform(get("/person/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ana"));
    }

    @Test
    void shouldReturn404WhenPersonNotFound() throws Exception {
        given(personService.getById(99L))
                .willThrow(new NotFoundException(ApiMessage.PERSON_NOT_FOUND.format(99L)));

        mockMvc.perform(get("/person/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value(ApiMessage.PERSON_NOT_FOUND.format(99L)));
    }

    // === CREATE ===

    @Test
    void shouldCreatePerson() throws Exception {
        given(personService.create(any(Person.class)))
                .willReturn(person(4L, "Marina"));

        mockMvc.perform(post("/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Marina",
                                  "birthDate": "1995-01-20",
                                  "admissionDate": "2022-04-10"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/person/4"))
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.name").value("Marina"));
    }

    @Test
    void shouldReturn409WhenIdConflicts() throws Exception {
        given(personService.create(any(Person.class)))
                .willThrow(new ConflictException(ApiMessage.PERSON_CONFLICT.format(1L)));

        mockMvc.perform(post("/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id": 1,
                                  "name": "Fake",
                                  "birthDate": "1990-01-01",
                                  "admissionDate": "2020-01-01"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"))
                .andExpect(jsonPath("$.message").value(ApiMessage.PERSON_CONFLICT.format(1L)));
    }

    @Test
    void shouldReturn400WhenCreatePayloadInvalid() throws Exception {
        mockMvc.perform(post("/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "admissionDate": "2020-03-15"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details[?(@.field=='name')]").isNotEmpty())
                .andExpect(jsonPath("$.details[?(@.field=='birthDate')]").isNotEmpty());
    }

    // === UPDATE ===

    @Test
    void shouldUpdatePerson() throws Exception {
        given(personService.update(eq(1L), any(Person.class)))
                .willReturn(person(1L, "Updated"));

        mockMvc.perform(put("/person/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Updated",
                                  "birthDate": "1990-05-10",
                                  "admissionDate": "2020-01-15"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Updated"));
    }

    // === PATCH ===

    @Test
    void shouldPatchPerson() throws Exception {
        given(personService.patch(eq(1L), eq("name"), eq("New Name")))
                .willReturn(new Person(1L, "New Name", LocalDate.of(1990, 5, 10), LocalDate.of(2020, 1, 15)));

        mockMvc.perform(patch("/person/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "field": "name",
                                  "value": "New Name"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New Name"));
    }

    @Test
    void shouldReturn400WhenPatchFieldIsBlank() throws Exception {
        mockMvc.perform(patch("/person/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "field": "",
                                  "value": "X"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void shouldReturn400WhenPatchResultsInInvalidState() throws Exception {
        given(personService.patch(eq(1L), eq("admissionDate"), eq("1989-01-01")))
                .willThrow(new ValidationException(
                        ApiMessage.ADMISSION_DATE_BEFORE_BIRTH_DATE.getMessage()));

        mockMvc.perform(patch("/person/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "field": "admissionDate",
                                  "value": "1989-01-01"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value(
                        ApiMessage.ADMISSION_DATE_BEFORE_BIRTH_DATE.getMessage()));
    }

    // === DELETE ===

    @Test
    void shouldDeletePerson() throws Exception {
        mockMvc.perform(delete("/person/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(personService).deleteById(1L);
    }

    // === AGE ===

    @Test
    void shouldGetAge() throws Exception {
        given(personService.getAgeById(1L, "years")).willReturn(31L);

        mockMvc.perform(get("/person/{id}/age", 1L).param("output", "years"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.output").value("years"))
                .andExpect(jsonPath("$.value").value(31));
    }

    @Test
    void shouldReturn400WhenAgeOutputInvalid() throws Exception {
        given(personService.getAgeById(1L, "invalid"))
                .willThrow(new IllegalArgumentException(ApiMessage.AGE_OUTPUT_INVALID.getMessage()));

        mockMvc.perform(get("/person/{id}/age", 1L).param("output", "invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value(ApiMessage.AGE_OUTPUT_INVALID.getMessage()));
    }

    // === SALARY ===

    @Test
    void shouldGetSalary() throws Exception {
        given(personService.getSalaryById(1L, "full")).willReturn(new BigDecimal("3259.36"));

        mockMvc.perform(get("/person/{id}/salary", 1L).param("output", "full"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.output").value("full"))
                .andExpect(jsonPath("$.value").value(3259.36));
    }

    @Test
    void shouldReturn400WhenSalaryOutputInvalid() throws Exception {
        given(personService.getSalaryById(1L, "invalid"))
                .willThrow(new IllegalArgumentException(ApiMessage.SALARY_OUTPUT_INVALID.getMessage()));

        mockMvc.perform(get("/person/{id}/salary", 1L).param("output", "invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value(ApiMessage.SALARY_OUTPUT_INVALID.getMessage()));
    }

    // === EDGE CASES ===

    @Test
    void shouldReturn400WhenIdIsNotNumeric() throws Exception {
        mockMvc.perform(get("/person/{id}", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void shouldReturn400WhenOutputParamIsMissing() throws Exception {
        mockMvc.perform(get("/person/{id}/age", 1L))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void shouldReturn400WhenUnknownFieldInCreatePayload() throws Exception {
        mockMvc.perform(post("/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Maria",
                                  "birthDate": "2000-01-01",
                                  "admissionDate": "2020-01-01",
                                  "unknownField": "x"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    // === Helper ===

    private Person person(Long id, String name) {
        return new Person(id, name, LocalDate.of(1990, 5, 10), LocalDate.of(2020, 1, 15));
    }
}
