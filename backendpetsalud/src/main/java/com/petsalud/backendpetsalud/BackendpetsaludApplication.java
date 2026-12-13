package com.petsalud.backendpetsalud;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Map;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(
		title = "PETSALUD API",
		version = "1.0.0",
		description = "API REST para la gestión de citas, mascotas, expedientes médicos, productos, ventas y recompensas."
), security = @SecurityRequirement(name = "basicAuth"))
@SecurityScheme(
		name = "basicAuth",
		type = SecuritySchemeType.HTTP,
		scheme = "basic",
		description = "Autenticación HTTP Basic usando el email y contraseña registrados."
)
public class BackendpetsaludApplication {

	public static void main(String[] args) {
		SpringApplication application = new SpringApplication(BackendpetsaludApplication.class);
		application.setDefaultProperties(Map.of("spring.profiles.default", "h2"));
		application.run(args);
	}

}
