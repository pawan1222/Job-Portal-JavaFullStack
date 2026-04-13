package com.capg.authservice.dto.request;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegisterRequestValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void whenAllFieldsValid_thenNoViolations() {
        RegisterRequest request = new RegisterRequest();
        request.setName("John Doe");
        request.setEmail("john.doe@gmail.com");
        request.setPassword("password123");
        request.setPhone("1234567890");
        request.setRole("JOB_SEEKER");

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty(), "Should have no violations for valid data");
    }

    @Test
    void whenEmailNotGmail_thenViolation() {
        RegisterRequest request = new RegisterRequest();
        request.setName("John Doe");
        request.setEmail("john.doe@yahoo.com"); // Invalid domain
        request.setPassword("password123");
        request.setPhone("1234567890");
        request.setRole("JOB_SEEKER");

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("Only @gmail.com email addresses are allowed", violations.iterator().next().getMessage());
    }

    @Test
    void whenPhoneNot10Digits_thenViolation() {
        RegisterRequest request = new RegisterRequest();
        request.setName("John Doe");
        request.setEmail("john.doe@gmail.com");
        request.setPassword("password123");
        request.setPhone("12345"); // Too short
        request.setRole("JOB_SEEKER");

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("Phone number must be exactly 10 digits", violations.iterator().next().getMessage());
    }

    @Test
    void whenPasswordTooShort_thenViolation() {
        RegisterRequest request = new RegisterRequest();
        request.setName("John Doe");
        request.setEmail("john.doe@gmail.com");
        request.setPassword("123"); // Too short
        request.setPhone("1234567890");
        request.setRole("JOB_SEEKER");

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("Password must be at least 6 characters", violations.iterator().next().getMessage());
    }
}
