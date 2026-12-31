
package com.stockpilot.backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI stockPilotOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("StockPilot API")
                        .description("""
                                Smart Inventory and Order Management System.

                                Provides APIs for managing products, categories,
                                suppliers, customers, purchase orders, sales orders,
                                inventory and stock movement history.

                                Authentication is handled using JWT.
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("StockPilot Development Team")
                        )
                )
                .components(
                        new Components()
                                .addSecuritySchemes(
                                        "bearerAuth",
                                        new SecurityScheme()
                                                .type(SecurityScheme.Type.HTTP)
                                                .scheme("bearer")
                                                .bearerFormat("JWT")
                                )
                );
    }
}
