package com.capg.authservice.entity;

import com.capg.authservice.enums.UserRole;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class UserTest {

    @Test
    void userGettersAndSetters_workCorrectly() {
        User user = new User();
        user.setId(1L);
        user.setName("Test");
        user.setEmail("test@gmail.com");
        user.setPassword("pass");
        user.setRole(UserRole.JOB_SEEKER);
        user.setPhone("123");
        LocalDateTime now = LocalDateTime.now();
        user.setCreatedAt(now);

        assertEquals(1L, user.getId());
        assertEquals("Test", user.getName());
        assertEquals("test@gmail.com", user.getEmail());
        assertEquals("pass", user.getPassword());
        assertEquals(UserRole.JOB_SEEKER, user.getRole());
        assertEquals("123", user.getPhone());
        assertEquals(now, user.getCreatedAt());
        
        user.onCreate();
        assertNotNull(user.getCreatedAt());
    }
}
