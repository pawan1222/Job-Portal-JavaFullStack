package com.capg.ApplicationService.controller;

import com.capg.ApplicationService.dto.*;
import com.capg.ApplicationService.service.ApplicationService;
import com.capg.ApplicationService.service.CloudinaryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ApplicationControllerTest {

    @Mock
    private ApplicationService service;

    @Mock
    private CloudinaryService cloudinaryService;

    @InjectMocks
    private ApplicationController controller;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
    }

    @Test
    void apply_success() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "resume.pdf", "application/pdf", "dummy pdf content".getBytes());
        
        when(cloudinaryService.uploadResume(any())).thenReturn(Map.of("url", "http://res.url", "publicId", "pub123"));
        
        ApplicationResponse response = new ApplicationResponse();
        response.setId(1L);
        when(service.apply(any(ApplicationRequest.class), anyLong(), anyString())).thenReturn(response);

        mockMvc.perform(multipart("/api/applications/apply")
                .file(file)
                .param("jobId", "10")
                .param("applicantEmail", "test@test.com")
                .param("jobTitle", "Dev")
                .param("company", "Acme")
                .header("X-User-Id", "1")
                .header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getUserApps_success() throws Exception {
        ApplicationResponse response = new ApplicationResponse();
        response.setId(1L);
        when(service.getUserApplications(anyLong(), anyLong(), anyString())).thenReturn(List.of(response));

        mockMvc.perform(get("/api/applications/user/1")
                .header("X-User-Id", "1")
                .header("X-User-Role", "JOB_SEEKER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void getJobApps_success() throws Exception {
        ApplicationResponse response = new ApplicationResponse();
        response.setId(1L);
        when(service.getJobApplicants(anyLong(), anyLong(), anyString())).thenReturn(List.of(response));

        mockMvc.perform(get("/api/applications/job/10")
                .header("X-User-Id", "2")
                .header("X-User-Role", "RECRUITER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void updateStatus_success() throws Exception {
        StatusUpdateRequest request = new StatusUpdateRequest(1L, "Acme", "SHORTLISTED");
        ApplicationResponse response = new ApplicationResponse();
        response.setId(1L);
        response.setStatus(com.capg.ApplicationService.entity.ApplicationStatus.SHORTLISTED);

        when(service.updateStatus(any(StatusUpdateRequest.class), anyLong(), anyString())).thenReturn(response);

        mockMvc.perform(put("/api/applications/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
                .header("X-User-Id", "2")
                .header("X-User-Role", "RECRUITER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SHORTLISTED"));
    }

    @Test
    void scheduleInterview_success() throws Exception {
        InterviewScheduleRequest request = new InterviewScheduleRequest();
        request.setApplicationId(1L);
        request.setInterviewLink("http://zoom.com");

        ApplicationResponse response = new ApplicationResponse();
        response.setId(1L);
        response.setInterviewLink("http://zoom.com");

        when(service.scheduleInterview(any(InterviewScheduleRequest.class), anyLong(), anyString())).thenReturn(response);

        mockMvc.perform(put("/api/applications/interview-schedule")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
                .header("X-User-Id", "2")
                .header("X-User-Role", "RECRUITER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.interviewLink").value("http://zoom.com"));
    }

    @Test
    void offerCandidate_success() throws Exception {
        MockMultipartFile file = new MockMultipartFile("offerLetterPdf", "offer.pdf", "application/pdf", "dummy content".getBytes());
        
        ApplicationResponse response = new ApplicationResponse();
        response.setId(1L);
        response.setOfferMessage("Congrats!");

        when(service.offerCandidate(anyLong(), anyString(), any(), anyLong(), anyString())).thenReturn(response);

        mockMvc.perform(multipart(HttpMethod.PUT, "/api/applications/offer")
                .file(file)
                .param("applicationId", "1")
                .param("offerMessage", "Congrats!")
                .header("X-User-Id", "2")
                .header("X-User-Role", "RECRUITER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.offerMessage").value("Congrats!"));
    }

    @Test
    void rejectCandidate_success() throws Exception {
        RejectCandidateRequest request = new RejectCandidateRequest();
        request.setApplicationId(1L);
        request.setRejectionMessage("Sorry!");

        ApplicationResponse response = new ApplicationResponse();
        response.setId(1L);
        response.setStatus(com.capg.ApplicationService.entity.ApplicationStatus.REJECTED);

        when(service.rejectCandidate(any(RejectCandidateRequest.class), anyLong(), anyString())).thenReturn(response);

        mockMvc.perform(put("/api/applications/reject")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
                .header("X-User-Id", "2")
                .header("X-User-Role", "RECRUITER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"));
    }
}
