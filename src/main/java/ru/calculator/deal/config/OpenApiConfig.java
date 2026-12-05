package ru.calculator.deal.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI dealOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Deal Service API")
                        .description(
                                "API микросервиса оформления кредитных заявок"
                        )
                        .version("1.0.0"));
    }
}