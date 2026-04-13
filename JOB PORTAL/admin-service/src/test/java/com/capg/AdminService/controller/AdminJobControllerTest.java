package com.capg.AdminService.controller;

import com.capg.AdminService.dto.JobResponseDto;
import com.capg.AdminService.dto.PagedResponse;
import com.capg.AdminService.service.AdminJobService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminJobControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AdminJobService adminJobService;

    @InjectMocks
    private AdminJobController adminJobController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(adminJobController).build();
    }

    @Test
    void getAllJobs_ShouldReturnPagedResponse() throws Exception {
        PagedResponse<JobResponseDto> pagedResponse = new PagedResponse<>();
        pagedResponse.setContent(Collections.singletonList(new JobResponseDto()));
        pagedResponse.setTotalElements(1);

        when(adminJobService.getAllJobs(anyString(), anyInt(), anyInt(), anyString(), anyString()))
                .thenReturn(pagedResponse);

        mockMvc.perform(get("/api/admin/jobs")
                        .header("X-User-Id", "1")
                        .header("X-User-Role", "ADMIN")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sortBy", "createdAt")
                        .param("direction", "desc")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getJobById_ShouldReturnJob() throws Exception {
        JobResponseDto response = new JobResponseDto();

        when(adminJobService.getJobById(anyString(), anyLong()))
                .thenReturn(response);

        mockMvc.perform(get("/api/admin/jobs/100")
                        .header("X-User-Id", "1")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void deleteJob_ShouldReturnNoContent() throws Exception {
        doNothing().when(adminJobService).deleteJob(anyString(), anyLong());

        mockMvc.perform(delete("/api/admin/jobs/100")
                        .header("X-User-Id", "1")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }
}
