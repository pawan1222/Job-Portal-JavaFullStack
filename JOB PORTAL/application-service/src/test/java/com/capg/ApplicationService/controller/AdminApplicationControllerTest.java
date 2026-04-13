package com.capg.ApplicationService.controller;

import com.capg.ApplicationService.dto.ApplicationResponse;
import com.capg.ApplicationService.service.AdminApplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@WebMvcTest(AdminApplicationController.class)
class AdminApplicationControllerTest {

    @MockBean
    private AdminApplicationService service;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getAllApplications_success() throws Exception {
        ApplicationResponse response = new ApplicationResponse();
        response.setId(1L);
        when(service.getAllApplications(anyLong(), anyString(), anyInt(), anyInt()))
                .thenReturn(new PageImpl<>(List.of(response)));

        mockMvc.perform(get("/api/admin/applications")
                .param("page", "0")
                .param("size", "10")
                .header("X-User-Id", "1")
                .header("X-User-Role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1));
    }

    @Test
    void getApplicationById_success() throws Exception {
        ApplicationResponse response = new ApplicationResponse();
        response.setId(10L);
        when(service.getApplicationById(anyLong(), anyLong(), anyString())).thenReturn(response);

        mockMvc.perform(get("/api/admin/applications/10")
                .header("X-User-Id", "1")
                .header("X-User-Role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void deleteApplication_success() throws Exception {
        mockMvc.perform(delete("/api/admin/applications/10")
                .header("X-User-Id", "1")
                .header("X-User-Role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Application deleted successfully"));

        verify(service).deleteApplication(10L, 1L, "ADMIN");
    }
}
