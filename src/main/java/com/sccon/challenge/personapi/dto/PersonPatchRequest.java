package com.sccon.challenge.personapi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;

@JsonIgnoreProperties(ignoreUnknown = false)
public record PersonPatchRequest(
        @NotBlank(message = "Campo 'field' é obrigatório")
        String field,
        @NotBlank(message = "Campo 'value' é obrigatório")
        String value
) {
}
