package com.capg.ApplicationService.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class InterviewScheduleRequest {
    private Long applicationId;
    private String interviewLink;
    private LocalDateTime interviewDateTime;
    private String interviewMessage;
}
