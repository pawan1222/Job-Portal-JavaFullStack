package com.capg.ApplicationService.dto;

import lombok.Data;

@Data
public class RejectCandidateRequest {
    private Long applicationId;
    private String rejectionMessage;
}
