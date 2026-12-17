package org.marco.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@OpenAPIDefinition(info = @Info(title = "Gym CRM API", version = "1.0",
        description = "Manage trainee and trainer accounts, trainer assignments, and training records."))
@SecurityScheme(name = "basicAuth", type = SecuritySchemeType.HTTP, scheme = "basic",
        description = "Authenticate with the username and password of an active account.")
@Configuration(proxyBeanMethods = false)
public class AppConfig {
}
