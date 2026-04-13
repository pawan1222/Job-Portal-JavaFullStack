package com.capg.NotificationService.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationRejectedDto {
    private Long applicationId;
    private String applicantEmail;
    private String jobTitle;
    private String company;
    private String rejectionMessage;
    private String status;
}
