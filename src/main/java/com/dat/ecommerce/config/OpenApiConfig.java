package com.dat.ecommerce.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "E-commerce API",
                version = "v1",
                description = "API cho user CRUD với mật khẩu hash",
                contact = @Contact(name = "Ecommerce Team", email = "team@example.com")
        ),
        servers = @Server(url = "/")
)
public class OpenApiConfig {
    
}
