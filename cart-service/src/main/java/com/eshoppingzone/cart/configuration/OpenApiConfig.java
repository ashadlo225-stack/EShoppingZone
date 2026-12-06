package com.eshoppingzone.cart.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI cartServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("EShoppingZone - Shopping Cart Service API")
                        .description("REST API documentation for Customer Shopping Carts, Cart Items, and Real-time Pricing Calculations")
                        .version("1.0.0")
                        .contact(new Contact().name("EShoppingZone Engineering").email("support@eshoppingzone.com"))
                        .license(new License().name("Apache 2.0").url("https://spring.io")));
    }
}
