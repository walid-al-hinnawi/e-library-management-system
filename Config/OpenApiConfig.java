package com.testingSecurity.beCareful.Config;


import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;

@OpenAPIDefinition(
        info = @Info(
                contact = @Contact(
                        name = "Final project ",
                        email = "walidalhinawe123@gmail.com",
                        url = "https://final_project.com"
                ),
                description = "openApi documentation",
                title = "openApi specification",
                version = "1.0",
                license = @License(name = "license")
                , termsOfService = "https://final_project.com/terms "
        ),
        servers = {
                @Server(url = "http://localhost.8080")
        },
        security = {
                @SecurityRequirement(
                        name = "bearerAuth"
                )
        }
)

@SecurityScheme(
        name = "bearerAuth",
        description = "jwt auth desc",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "Jwt",
        in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
}
