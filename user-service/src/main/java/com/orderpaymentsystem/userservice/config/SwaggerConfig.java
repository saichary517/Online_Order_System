package com.orderpaymentsystem.userservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI 3 configuration for the User Service.
 * Provides API documentation accessible at /swagger-ui.html
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI userServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("User Service API")
                        .description("REST API for User Registration and Management in the Order & Payment System")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Order Payment System")
                                .email("admin@orderpaymentsystem.com")));
    }
}
