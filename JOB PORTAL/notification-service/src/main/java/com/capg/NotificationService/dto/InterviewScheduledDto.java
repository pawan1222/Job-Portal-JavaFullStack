package com.capg.NotificationService.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InterviewScheduledDto {
    private Long applicationId;
    private String applicantEmail;
    private String jobTitle;
    private String company;
    private String interviewLink;
    private LocalDateTime interviewDateTime;
    private String interviewMessage;
    private String status;
}
