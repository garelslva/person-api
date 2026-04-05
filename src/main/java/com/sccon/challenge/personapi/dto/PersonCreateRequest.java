package com.sccon.challenge.personapi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = false)
public record PersonCreateRequest(
        Long id,
        @NotBlank(message = "Nome é obrigatório e não pode ser vazio")
        String name,
        @NotNull(message = "Data de nascimento é obrigatória")
        LocalDate birthDate,
        @NotNull(message = "Data de admissão é obrigatória")
        LocalDate admissionDate
) {
}
