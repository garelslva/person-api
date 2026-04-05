package com.sccon.challenge.personapi.controller;

import com.sccon.challenge.personapi.converter.PersonConverter;
import com.sccon.challenge.personapi.dto.PersonAgeResponse;
import com.sccon.challenge.personapi.dto.PersonCreateRequest;
import com.sccon.challenge.personapi.dto.PersonPatchRequest;
import com.sccon.challenge.personapi.dto.PersonResponse;
import com.sccon.challenge.personapi.dto.PersonSalaryResponse;
import com.sccon.challenge.personapi.dto.PersonUpdateRequest;
import com.sccon.challenge.personapi.model.Person;
import com.sccon.challenge.personapi.service.PersonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(path = "/person", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Person", description = "Gerenciamento de pessoas em memória")
public class PersonController {

    private final PersonService personService;

    public PersonController(PersonService personService) {
        this.personService = personService;
    }

    @GetMapping
    @Operation(summary = "Listar todas as pessoas", description = "Retorna lista de pessoas ordenada alfabeticamente por nome")
    @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    public List<PersonResponse> listAll() {
        return personService.listAll().stream()
                .map(PersonConverter::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar pessoa por ID", description = "Retorna uma pessoa específica pelo ID informado")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pessoa encontrada"),
            @ApiResponse(responseCode = "404", description = "Pessoa não encontrada")
    })
    public PersonResponse getById(
            @Parameter(description = "ID da pessoa") @PathVariable Long id) {
        return PersonConverter.toResponse(personService.getById(id));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Criar pessoa", description = "Cria uma nova pessoa. Se ID não for informado, será gerado automaticamente (maior ID + 1). Se ID informado já existir, retorna conflito.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pessoa criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos"),
            @ApiResponse(responseCode = "409", description = "Conflito — ID já existe")
    })
    public ResponseEntity<PersonResponse> create(
            @Valid @RequestBody PersonCreateRequest request) {
        Person created = personService.create(PersonConverter.toModel(request));
        PersonResponse response = PersonConverter.toResponse(created);
        return ResponseEntity
                .created(URI.create("/person/" + response.id()))
                .body(response);
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Atualizar pessoa (completo)", description = "Substitui todos os dados de uma pessoa existente. O ID vem exclusivamente da URL.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pessoa atualizada"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos"),
            @ApiResponse(responseCode = "404", description = "Pessoa não encontrada")
    })
    public PersonResponse update(
            @Parameter(description = "ID da pessoa") @PathVariable Long id,
            @Valid @RequestBody PersonUpdateRequest request) {
        Person updated = personService.update(id, PersonConverter.toModel(id, request));
        return PersonConverter.toResponse(updated);
    }

    @PatchMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Atualizar atributo (parcial)", description = "Atualiza exatamente um atributo da pessoa. Usar contrato {\"field\": \"<name|birthDate|admissionDate>\", \"value\": \"<valor>\"}. O campo 'id' não pode ser alterado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Atributo atualizado"),
            @ApiResponse(responseCode = "400", description = "Campo ou valor inválido"),
            @ApiResponse(responseCode = "404", description = "Pessoa não encontrada")
    })
    public PersonResponse patch(
            @Parameter(description = "ID da pessoa") @PathVariable Long id,
            @Valid @RequestBody PersonPatchRequest request) {
        Person patched = personService.patch(id, request.field(), request.value());
        return PersonConverter.toResponse(patched);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover pessoa", description = "Remove uma pessoa pelo ID informado")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Pessoa removida"),
            @ApiResponse(responseCode = "404", description = "Pessoa não encontrada")
    })
    public ResponseEntity<Void> deleteById(
            @Parameter(description = "ID da pessoa") @PathVariable Long id) {
        personService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/age")
    @Operation(summary = "Calcular idade", description = "Retorna a idade atual da pessoa em dias, meses ou anos completos")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Idade calculada"),
            @ApiResponse(responseCode = "400", description = "Parâmetro output inválido"),
            @ApiResponse(responseCode = "404", description = "Pessoa não encontrada")
    })
    public PersonAgeResponse getAgeById(
            @Parameter(description = "ID da pessoa") @PathVariable Long id,
            @Parameter(description = "Formato: days, months ou years") @RequestParam String output) {
        Long age = personService.getAgeById(id, output);
        return PersonConverter.toAgeResponse(id, output, age);
    }

    @GetMapping("/{id}/salary")
    @Operation(summary = "Calcular salário", description = "Retorna o salário da pessoa em valor integral (full) ou em quantidade de salários mínimos (min). Salário inicial R$1.558,00 com acréscimo anual de 18% + R$500. Salário mínimo de referência: R$1.302,00. Arredondamento para cima com 2 casas decimais.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Salário calculado"),
            @ApiResponse(responseCode = "400", description = "Parâmetro output inválido"),
            @ApiResponse(responseCode = "404", description = "Pessoa não encontrada")
    })
    public PersonSalaryResponse getSalaryById(
            @Parameter(description = "ID da pessoa") @PathVariable Long id,
            @Parameter(description = "Formato: full ou min") @RequestParam String output) {
        return PersonConverter.toSalaryResponse(id, output, personService.getSalaryById(id, output));
    }
}
