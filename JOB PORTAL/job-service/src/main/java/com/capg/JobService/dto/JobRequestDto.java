package com.capg.JobService.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class JobRequestDto {
    @NotBlank
    private String title;
    @NotBlank
    private String companyName;
    @NotBlank
    private String location;
    @NotNull
    private Double salary;
    @NotNull
    private Integer experience;
    @NotBlank
    private String description;
    @NotBlank
    @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@gmail\\.com$", message = "Only @gmail.com email addresses are allowed")
    private String recruiterEmail;
}

