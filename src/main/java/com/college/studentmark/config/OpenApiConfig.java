package com.college.studentmark.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures the OpenAPI (Swagger) documentation.
 * Swagger UI is available at /swagger-ui.html when the app is running.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI studentMarkOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Student Mark Management API")
                        .description("REST API for managing student marks — CRUD operations and reports")
                        .version("1.0.0"));
    }
}
