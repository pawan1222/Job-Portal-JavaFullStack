package com.capg.JobService.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JobRequestValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void whenAllFieldsValid_thenNoViolations() {
        JobRequestDto request = new JobRequestDto();
        request.setTitle("Software Engineer");
        request.setCompanyName("Tech Company");
        request.setLocation("Pune");
        request.setSalary(150000.0);
        request.setExperience(2);
        request.setDescription("Design and build scalable applications.");
        request.setRecruiterEmail("recruiter@gmail.com");

        Set<ConstraintViolation<JobRequestDto>> violations = validator.validate(request);
        assertTrue(violations.isEmpty(), "Should have no violations for valid data");
    }

    @Test
    void whenEmailNotGmail_thenViolation() {
        JobRequestDto request = new JobRequestDto();
        request.setTitle("Software Engineer");
        request.setCompanyName("Tech Company");
        request.setLocation("Pune");
        request.setSalary(150000.0);
        request.setExperience(2);
        request.setDescription("Design and build scalable applications.");
        request.setRecruiterEmail("recruiter@company.com"); // Invalid domain

        Set<ConstraintViolation<JobRequestDto>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("Only @gmail.com email addresses are allowed", violations.iterator().next().getMessage());
    }

    @Test
    void whenTitleIsEmpty_thenViolation() {
        JobRequestDto request = new JobRequestDto();
        request.setTitle(""); // Not blank
        request.setCompanyName("Tech Company");
        request.setLocation("Pune");
        request.setSalary(150000.0);
        request.setExperience(2);
        request.setDescription("Design and build scalable applications.");
        request.setRecruiterEmail("recruiter@gmail.com");

        Set<ConstraintViolation<JobRequestDto>> violations = validator.validate(request);
        assertFalse(violations.isEmpty(), "Should have violations for empty title");
    }

    private void assertFalse(boolean condition, String message) {
        if (condition) throw new AssertionError(message);
    }
}
