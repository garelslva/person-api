package com.sccon.challenge.personapi.message;

public enum ApiMessage {

    // Validation - general
    REQUEST_MUST_NOT_BE_NULL("Requisição não deve ser nula"),
    INVALID_REQUEST_DATA("Dados da requisição são inválidos"),

    // Validation - name
    NAME_REQUIRED("Nome é obrigatório e não pode ser vazio"),

    // Validation - birthDate
    BIRTH_DATE_REQUIRED("Data de nascimento é obrigatória"),
    BIRTH_DATE_MUST_NOT_BE_FUTURE("Data de nascimento não pode ser futura"),

    // Validation - admissionDate
    ADMISSION_DATE_REQUIRED("Data de admissão é obrigatória"),
    ADMISSION_DATE_MUST_NOT_BE_FUTURE("Data de admissão não pode ser futura"),
    ADMISSION_DATE_BEFORE_BIRTH_DATE("Data de admissão não pode ser anterior à data de nascimento"),

    // Validation - PATCH
    PATCH_FIELD_INVALID("Campo não permitido para atualização. Campos válidos: name, birthDate, admissionDate"),
    PATCH_VALUE_INVALID("Valor inválido para o campo informado"),
    PATCH_NAME_MUST_NOT_BE_BLANK("Nome não pode ser vazio"),
    PATCH_DATE_INVALID_FORMAT("Valor deve ser uma data ISO-8601 válida (yyyy-MM-dd)"),
    PATCH_DATE_MUST_NOT_BE_FUTURE("Data informada não pode ser futura"),

    // Error - not found
    PERSON_NOT_FOUND("Pessoa com id %d não foi encontrada"),

    // Error - conflict
    PERSON_CONFLICT("Já existe pessoa cadastrada com o id %d"),

    // Error - age output
    AGE_OUTPUT_INVALID("Parâmetro output deve ser days, months ou years"),

    // Error - salary output
    SALARY_OUTPUT_INVALID("Parâmetro output deve ser min ou full"),

    // Error - missing parameter
    MISSING_PARAMETER("Parâmetro obrigatório ausente: %s"),

    // Error - invalid parameter type
    INVALID_PARAMETER_TYPE("Parâmetro '%s' com valor inválido");

    private final String message;

    ApiMessage(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public String format(Object... args) {
        return String.format(message, args);
    }
}
