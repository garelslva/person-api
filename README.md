# Person API — SCCON Geospatial

API REST em Java + Spring Boot para gerenciamento de pessoas em memória, com cálculo de idade e salário.

## Pré-requisitos

- Java 21
- Maven 3.8+

## Como rodar

```bash
mvn spring-boot:run
```

A aplicação inicia na porta 8080 com 3 pessoas pré-cadastradas.

## Como testar

```bash
mvn test
```

## Documentação Swagger

Após iniciar a aplicação, acesse:

```
http://localhost:8080/swagger-ui.html
```

## Endpoints

| Método | Path | Descrição |
|--------|------|-----------|
| GET | /person | Lista todas as pessoas ordenadas por nome |
| GET | /person/{id} | Busca pessoa por ID |
| POST | /person | Cria nova pessoa |
| PUT | /person/{id} | Atualiza pessoa (substituição completa) |
| PATCH | /person/{id} | Atualiza um atributo da pessoa |
| DELETE | /person/{id} | Remove pessoa |
| GET | /person/{id}/age?output={days\|months\|years} | Calcula idade |
| GET | /person/{id}/salary?output={full\|min} | Calcula salário |

## Contrato do PATCH

O endpoint PATCH utiliza um contrato estruturado com `field` e `value`:

```json
{
  "field": "name",
  "value": "Novo Nome"
}
```

Campos permitidos: `name`, `birthDate`, `admissionDate`. O campo `id` não pode ser alterado.

## Regras de Salário

- Salário inicial: R$ 1.558,00
- A cada ano completo na empresa: acréscimo de 18% do valor + R$ 500,00
- `output=full`: salário em reais (2 casas decimais, arredondamento para cima)
- `output=min`: quantidade de salários mínimos (2 casas decimais, arredondamento para cima)
- Salário mínimo de referência: R$ 1.302,00

## Status HTTP

| Status | Quando |
|--------|--------|
| 200 | Sucesso |
| 201 | Pessoa criada (com header Location) |
| 204 | Pessoa removida |
| 400 | Dados inválidos ou parâmetro incorreto |
| 404 | Pessoa não encontrada |
| 409 | ID já existe |

## Tecnologias

- Java 21
- Spring Boot 3.3.5
- Maven
- ConcurrentHashMap (armazenamento em memória)
- BigDecimal (cálculos monetários)
- Clock (testabilidade temporal)
- SpringDoc OpenAPI (Swagger)
