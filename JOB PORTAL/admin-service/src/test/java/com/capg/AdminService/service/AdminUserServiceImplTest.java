package com.capg.AdminService.service;

import com.capg.AdminService.client.UserClient;
import com.capg.AdminService.dto.AdminUserUpdateRequest;
import com.capg.AdminService.dto.PagedResponse;
import com.capg.AdminService.dto.UserResponse;
import com.capg.AdminService.util.AdminRoleValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceImplTest {

    @Mock
    private UserClient userClient;

    @InjectMocks
    private AdminUserServiceImpl adminUserService;

    private UserResponse sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new UserResponse();
        sampleUser.setId(1L);
        sampleUser.setName("Admin Test");
        sampleUser.setEmail("admin.test@gmail.com");
    }

    @Test
    void getAllUsers_Success() {
        PagedResponse<UserResponse> page = new PagedResponse<>();
        page.setContent(List.of(sampleUser));
        
        when(userClient.getAllUsers(anyString(), anyInt(), anyInt())).thenReturn(page);
        
        PagedResponse<UserResponse> result = adminUserService.getAllUsers("auth", "ADMIN", 0, 10);
        
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(userClient).getAllUsers("auth", 0, 10);
    }

    @Test
    void getUserById_Success() {
        when(userClient.getUserById(anyString(), anyLong())).thenReturn(sampleUser);
        
        UserResponse result = adminUserService.getUserById("auth", "ADMIN", 1L);
        
        assertEquals(1L, result.getId());
        verify(userClient).getUserById("auth", 1L);
    }

    @Test
    void updateUser_Success() {
        AdminUserUpdateRequest request = new AdminUserUpdateRequest();
        when(userClient.updateUser(anyString(), anyLong(), any())).thenReturn(sampleUser);
        
        UserResponse result = adminUserService.updateUser("auth", "ADMIN", 1L, request);
        
        assertNotNull(result);
        verify(userClient).updateUser("auth", 1L, request);
    }

    @Test
    void deleteUser_Success() {
        when(userClient.deleteUserById(anyString(), anyLong())).thenReturn(Map.of("message", "Deleted"));
        
        Map<String, String> result = adminUserService.deleteUser("auth", "ADMIN", 1L);
        
        assertEquals("Deleted", result.get("message"));
        verify(userClient).deleteUserById("auth", 1L);
    }

    @Test
    void testFallbacks() throws Exception {
        java.lang.reflect.Method getAllUsersFallback = AdminUserServiceImpl.class.getDeclaredMethod("getAllUsersFallback", String.class, String.class, int.class, int.class, Throwable.class);
        getAllUsersFallback.setAccessible(true);
        try {
            getAllUsersFallback.invoke(adminUserService, "auth", "ADMIN", 0, 10, new RuntimeException("test"));
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertEquals(com.capg.AdminService.exception.DownstreamServiceUnavailableException.class, e.getTargetException().getClass());
        }

        java.lang.reflect.Method getUserByIdFallback = AdminUserServiceImpl.class.getDeclaredMethod("getUserByIdFallback", String.class, String.class, Long.class, Throwable.class);
        getUserByIdFallback.setAccessible(true);
        try {
            getUserByIdFallback.invoke(adminUserService, "auth", "ADMIN", 1L, new RuntimeException("test"));
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertEquals(com.capg.AdminService.exception.DownstreamServiceUnavailableException.class, e.getTargetException().getClass());
        }

        java.lang.reflect.Method getUserByEmailFallback = AdminUserServiceImpl.class.getDeclaredMethod("getUserByEmailFallback", String.class, String.class, String.class, Throwable.class);
        getUserByEmailFallback.setAccessible(true);
        try {
            getUserByEmailFallback.invoke(adminUserService, "auth", "ADMIN", "email", new RuntimeException("test"));
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertEquals(com.capg.AdminService.exception.DownstreamServiceUnavailableException.class, e.getTargetException().getClass());
        }

        java.lang.reflect.Method updateUserFallback = AdminUserServiceImpl.class.getDeclaredMethod("updateUserFallback", String.class, String.class, Long.class, AdminUserUpdateRequest.class, Throwable.class);
        updateUserFallback.setAccessible(true);
        try {
            updateUserFallback.invoke(adminUserService, "auth", "ADMIN", 1L, new AdminUserUpdateRequest(), new RuntimeException("test"));
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertEquals(com.capg.AdminService.exception.DownstreamServiceUnavailableException.class, e.getTargetException().getClass());
        }

        java.lang.reflect.Method deleteUserFallback = AdminUserServiceImpl.class.getDeclaredMethod("deleteUserFallback", String.class, String.class, Long.class, Throwable.class);
        deleteUserFallback.setAccessible(true);
        try {
            deleteUserFallback.invoke(adminUserService, "auth", "ADMIN", 1L, new RuntimeException("test"));
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertEquals(com.capg.AdminService.exception.DownstreamServiceUnavailableException.class, e.getTargetException().getClass());
        }
    }
}
