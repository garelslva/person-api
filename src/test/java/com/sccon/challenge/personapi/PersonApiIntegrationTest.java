package com.sccon.challenge.personapi;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PersonApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // === SEED DATA ===

    @Test
    @Order(1)
    void shouldHaveThreeSeedPersonsOnStartup() throws Exception {
        mockMvc.perform(get("/person"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].name").value("Ana Costa"))
                .andExpect(jsonPath("$[1].name").value("Bruno Lima"))
                .andExpect(jsonPath("$[2].name").value("Carla Souza"));
    }

    // === CREATE ===

    @Test
    @Order(2)
    void shouldCreatePersonWithAutoId() throws Exception {
        mockMvc.perform(post("/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Daniela Reis",
                                  "birthDate": "1992-07-20",
                                  "admissionDate": "2021-03-01"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.name").value("Daniela Reis"));
    }

    @Test
    @Order(3)
    void shouldCreatePersonWithExplicitId() throws Exception {
        mockMvc.perform(post("/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id": 10,
                                  "name": "Eduardo Farias",
                                  "birthDate": "1985-11-30",
                                  "admissionDate": "2018-06-15"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    @Order(4)
    void shouldRejectCreateWithExistingId() throws Exception {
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
                .andExpect(jsonPath("$.code").value("CONFLICT"));
    }

    // === VALIDATION ===

    @Test
    @Order(5)
    void shouldRejectCreateWithoutBirthDate() throws Exception {
        mockMvc.perform(post("/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Invalid",
                                  "admissionDate": "2020-01-01"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details[?(@.field=='birthDate')]").isNotEmpty());
    }

    @Test
    @Order(6)
    void shouldRejectCreateWithEmptyName() throws Exception {
        mockMvc.perform(post("/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "birthDate": "1990-01-01",
                                  "admissionDate": "2020-01-01"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    // === GET BY ID ===

    @Test
    @Order(7)
    void shouldGetPersonById() throws Exception {
        mockMvc.perform(get("/person/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ana Costa"))
                .andExpect(jsonPath("$.birthDate").value("1995-03-15"))
                .andExpect(jsonPath("$.admissionDate").value("2020-06-01"));
    }

    @Test
    @Order(8)
    void shouldReturn404ForNonExistentPerson() throws Exception {
        mockMvc.perform(get("/person/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    // === UPDATE ===

    @Test
    @Order(9)
    void shouldUpdatePerson() throws Exception {
        mockMvc.perform(put("/person/{id}", 2L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Bruno Updated",
                                  "birthDate": "2000-08-22",
                                  "admissionDate": "2022-01-10"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.name").value("Bruno Updated"));
    }

    // === PATCH ===

    @Test
    @Order(10)
    void shouldPatchName() throws Exception {
        mockMvc.perform(patch("/person/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "field": "name",
                                  "value": "Ana Patched"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ana Patched"))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @Order(11)
    void shouldRejectPatchWithInvalidField() throws Exception {
        mockMvc.perform(patch("/person/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "field": "id",
                                  "value": "99"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    // === DELETE ===

    @Test
    @Order(12)
    void shouldDeletePerson() throws Exception {
        mockMvc.perform(delete("/person/{id}", 3L))
                .andExpect(status().isNoContent());

        // Confirm deleted
        mockMvc.perform(get("/person/{id}", 3L))
                .andExpect(status().isNotFound());
    }

    // === AGE ===

    @Test
    @Order(13)
    void shouldCalculateAge() throws Exception {
        mockMvc.perform(get("/person/{id}/age", 1L).param("output", "years"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.output").value("years"))
                .andExpect(jsonPath("$.value").isNumber());
    }

    @Test
    @Order(14)
    void shouldRejectInvalidAgeOutput() throws Exception {
        mockMvc.perform(get("/person/{id}/age", 1L).param("output", "invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    // === SALARY ===

    @Test
    @Order(15)
    void shouldCalculateSalary() throws Exception {
        mockMvc.perform(get("/person/{id}/salary", 1L).param("output", "full"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.output").value("full"))
                .andExpect(jsonPath("$.value").isNumber());
    }

    @Test
    @Order(16)
    void shouldRejectInvalidSalaryOutput() throws Exception {
        mockMvc.perform(get("/person/{id}/salary", 1L).param("output", "invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    // === EDGE CASES ===

    @Test
    @Order(17)
    void shouldReturn400ForNonNumericId() throws Exception {
        mockMvc.perform(get("/person/{id}", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    @Order(18)
    void shouldReturn400WhenOutputParamMissing() throws Exception {
        mockMvc.perform(get("/person/{id}/age", 1L))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }
}
