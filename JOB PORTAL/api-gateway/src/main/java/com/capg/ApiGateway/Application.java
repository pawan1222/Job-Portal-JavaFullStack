package com.capg.ApiGateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * API Gateway application entrypoint.
 *
 * This service runs Spring Cloud Gateway (WebFlux) on port 8080 and forwards requests
 * to downstream microservices (via Eureka service discovery) based on routes defined in
 * src/main/resources/application.properties.
 */
@SpringBootApplication
public class Application {
	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}
}
