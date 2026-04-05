package com.sccon.challenge.personapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Person API")
                        .description("API REST para gerenciamento de pessoas em memória. "
                                + "Suporta CRUD completo, cálculo de idade e cálculo de salário "
                                + "com base em regras de progressão anual.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("SCCON Geospatial")));
    }
}
