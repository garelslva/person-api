package com.sccon.challenge.personapi.dto;

import java.util.List;

public record ErrorResponse(
        String code,
        String message,
        List<ErrorDetail> details
) {
}
