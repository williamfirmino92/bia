package com.senac.loopi;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(
		info = @Info(
				title = "API Loopi",
				version = "1.0",
				description = "Documentação oficial da API do aplicativo Loopi - Projeto Integrador 4."
		)
)
public class LoopiApplication {

	public static void main(String[] args) {
		SpringApplication.run(LoopiApplication.class, args);
	}

}
