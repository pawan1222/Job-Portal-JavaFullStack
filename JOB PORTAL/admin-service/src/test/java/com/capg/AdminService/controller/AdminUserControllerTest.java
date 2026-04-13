package com.capg.AdminService.controller;

import com.capg.AdminService.dto.AdminUserUpdateRequest;
import com.capg.AdminService.dto.PagedResponse;
import com.capg.AdminService.dto.UserResponse;
import com.capg.AdminService.service.AdminUserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminUserControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AdminUserService adminUserService;

    @InjectMocks
    private AdminUserController adminUserController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(adminUserController).build();
    }

    @Test
    void getAllUsers_ShouldReturnPagedResponse() throws Exception {
        PagedResponse<UserResponse> pagedResponse = new PagedResponse<>();
        pagedResponse.setContent(Collections.singletonList(new UserResponse()));
        pagedResponse.setTotalElements(1);

        when(adminUserService.getAllUsers(anyString(), anyString(), anyInt(), anyInt()))
                .thenReturn(pagedResponse);

        mockMvc.perform(get("/api/admin/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token")
                        .header("X-User-Id", "1")
                        .header("X-User-Role", "ADMIN")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getUserById_ShouldReturnUser() throws Exception {
        UserResponse response = new UserResponse();
        response.setId(100L);

        when(adminUserService.getUserById(anyString(), anyString(), anyLong()))
                .thenReturn(response);

        mockMvc.perform(get("/api/admin/users/100")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token")
                        .header("X-User-Id", "1")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100));
    }

    @Test
    void getUserByEmail_ShouldReturnUser() throws Exception {
        UserResponse response = new UserResponse();
        response.setEmail("test@test.com");

        when(adminUserService.getUserByEmail(anyString(), anyString(), anyString()))
                .thenReturn(response);

        mockMvc.perform(get("/api/admin/users/email/test@test.com")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token")
                        .header("X-User-Id", "1")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@test.com"));
    }

    @Test
    void updateUser_ShouldReturnUpdatedUser() throws Exception {
        UserResponse response = new UserResponse();
        response.setId(100L);

        AdminUserUpdateRequest request = new AdminUserUpdateRequest();

        when(adminUserService.updateUser(anyString(), anyString(), anyLong(), any(AdminUserUpdateRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/admin/users/100")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token")
                        .header("X-User-Id", "1")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100));
    }

    @Test
    void deleteUser_ShouldReturnSuccessMessage() throws Exception {
        when(adminUserService.deleteUser(anyString(), anyString(), anyLong()))
                .thenReturn(Map.of("message", "User deleted successfully"));

        mockMvc.perform(delete("/api/admin/users/100")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token")
                        .header("X-User-Id", "1")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User deleted successfully"));
    }
}
