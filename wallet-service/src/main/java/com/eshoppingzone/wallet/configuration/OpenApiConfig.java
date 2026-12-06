package com.eshoppingzone.wallet.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI walletServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("EShoppingZone - E-Wallet & Payment Service API")
                        .description("REST API documentation for Digital Wallet, Balance Management, Direct Payments, Top-ups, and Statement History")
                        .version("1.0.0")
                        .contact(new Contact().name("EShoppingZone Engineering").email("support@eshoppingzone.com"))
                        .license(new License().name("Apache 2.0").url("https://spring.io")));
    }
}
