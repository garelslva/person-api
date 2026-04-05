package com.sccon.challenge.personapi.dto;

import java.math.BigDecimal;

public record PersonSalaryResponse(
        Long id,
        String output,
        BigDecimal value
) {
}
