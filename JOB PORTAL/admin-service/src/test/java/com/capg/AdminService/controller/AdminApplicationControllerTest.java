package com.capg.AdminService.controller;

import com.capg.AdminService.dto.ApplicationResponse;
import com.capg.AdminService.dto.PagedResponse;
import com.capg.AdminService.service.AdminApplicationService;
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

class AdminApplicationControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AdminApplicationService adminApplicationService;

    @InjectMocks
    private AdminApplicationController adminApplicationController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(adminApplicationController).build();
    }

    @Test
    void getAllApplications_ShouldReturnPagedResponse() throws Exception {
        PagedResponse<ApplicationResponse> pagedResponse = new PagedResponse<>();
        pagedResponse.setContent(Collections.singletonList(new ApplicationResponse()));
        pagedResponse.setTotalElements(1);

        when(adminApplicationService.getAllApplications(anyLong(), anyString(), anyInt(), anyInt()))
                .thenReturn(pagedResponse);

        mockMvc.perform(get("/api/admin/applications")
                        .header("X-User-Id", "1")
                        .header("X-User-Role", "ADMIN")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getApplicationById_ShouldReturnApplication() throws Exception {
        ApplicationResponse response = new ApplicationResponse();
        response.setId(100L);

        when(adminApplicationService.getApplicationById(anyLong(), anyLong(), anyString()))
                .thenReturn(response);

        mockMvc.perform(get("/api/admin/applications/100")
                        .header("X-User-Id", "1")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100));
    }

    @Test
    void deleteApplication_ShouldReturnSuccessMessage() throws Exception {
        doNothing().when(adminApplicationService).deleteApplication(anyLong(), anyLong(), anyString());

        mockMvc.perform(delete("/api/admin/applications/100")
                        .header("X-User-Id", "1")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Application deleted successfully"));
    }
}
