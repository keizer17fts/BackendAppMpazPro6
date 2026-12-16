package cl.mpaz.actividades.security;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApiConfig {
    @Bean OpenAPI api() {
        return new OpenAPI().components(new Components().addSecuritySchemes("sesion", new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer"))).addSecurityItem(new SecurityRequirement().addList("sesion"));
    }
}
