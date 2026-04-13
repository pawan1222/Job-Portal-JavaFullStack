package com.capg.authservice.controller;

import com.capg.authservice.dto.request.UserUpdateRequest;
import com.capg.authservice.dto.response.UserResponse;
import com.capg.authservice.entity.User;
import com.capg.authservice.enums.UserRole;
import com.capg.authservice.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.capg.authservice.security.JwtUtil;
import com.capg.authservice.security.UserDetailsServiceImpl;

import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = UserController.class)
@AutoConfigureMockMvc
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(username = "test@test.com", roles = "JOB_SEEKER")
    void getCurrentUser_success() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@test.com");
        user.setName("Test");
        user.setRole(UserRole.JOB_SEEKER);

        Mockito.when(userService.getUserByEmail("test@test.com")).thenReturn(user);

        mockMvc.perform(get("/api/user/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@test.com"));
    }

    @Test
    @WithMockUser(username = "test@test.com", roles = "JOB_SEEKER")
    void updateCurrentUser_success() throws Exception {
        UserUpdateRequest request = new UserUpdateRequest();
        request.setName("New Name");
        request.setCurrentPassword("oldPass");

        User updatedUser = new User();
        updatedUser.setId(1L);
        updatedUser.setName("New Name");
        updatedUser.setEmail("test@test.com");

        Mockito.when(userService.updateCurrentUser(eq("test@test.com"), any(User.class), eq("oldPass")))
                .thenReturn(updatedUser);

        mockMvc.perform(put("/api/user/me").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New Name"));
    }

    @Test
    @WithMockUser(username = "test@test.com", roles = "JOB_SEEKER")
    void deleteCurrentUser_success() throws Exception {
        User deletedUser = new User();
        deletedUser.setId(10L);

        Mockito.when(userService.deleteCurrentUser("test@test.com")).thenReturn(deletedUser);

        mockMvc.perform(delete("/api/user/me").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deletedUserId").value("10"));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void getUserById_success() throws Exception {
        User user = new User();
        user.setId(5L);
        user.setEmail("user5@test.com");

        Mockito.when(userService.getUserById(5L)).thenReturn(user);

        mockMvc.perform(get("/api/user/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void getUserByEmail_success() throws Exception {
        User user = new User();
        user.setId(5L);
        user.setEmail("user5@test.com");

        Mockito.when(userService.getUserByEmail("user5@test.com")).thenReturn(user);

        mockMvc.perform(get("/api/user/email/user5@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("user5@test.com"));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void getAllUsers_success() throws Exception {
        User user = new User();
        user.setId(1L);
        Page<User> page = new PageImpl<>(List.of(user));

        Mockito.when(userService.getAllUsers(anyInt(), anyInt())).thenReturn(page);

        mockMvc.perform(get("/api/user/getAll?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void deleteUserById_success() throws Exception {
        User deletedUser = new User();
        deletedUser.setId(5L);

        Mockito.when(userService.deleteUserById(5L)).thenReturn(deletedUser);

        mockMvc.perform(delete("/api/user/5").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deletedUserId").value("5"));
    }
}
