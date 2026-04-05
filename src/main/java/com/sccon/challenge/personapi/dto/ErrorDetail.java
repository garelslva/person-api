package com.sccon.challenge.personapi.dto;

public record ErrorDetail(
        String field,
        String reason
) {
}
