package com.eshoppingzone.coupon.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI couponServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("EShoppingZone - Coupon Service API")
                        .version("1.0.0")
                        .contact(new Contact().name("EShoppingZone Engineering").email("support@eshoppingzone.com")));
    }
}
