package com.capg.authservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * The entry point for the Auth Service microservice.
 */
@SpringBootApplication
public class AuthServiceApplication {

	/**
	 * Main method to launch the Spring Boot application.
	 */
	public static void main(String[] args) {
		SpringApplication.run(AuthServiceApplication.class, args);
		System.out.println("Auth Service Started...");
	}
}
