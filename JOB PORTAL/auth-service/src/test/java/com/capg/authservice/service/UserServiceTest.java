package com.capg.authservice.service;

import com.capg.authservice.entity.User;
import com.capg.authservice.enums.UserRole;
import com.capg.authservice.exception.DuplicateEmailException;
import com.capg.authservice.exception.InvalidCredentialsException;
import com.capg.authservice.exception.UserNotFoundException;
import com.capg.authservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EventPublisher eventPublisher;

    @InjectMocks
    private UserService userService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new User();
        sampleUser.setId(1L);
        sampleUser.setName("Test User");
        sampleUser.setEmail("test@gmail.com");
        sampleUser.setPassword("encodedPassword");
        sampleUser.setRole(UserRole.JOB_SEEKER);
        sampleUser.setPhone("1234567890");
    }

    @Test
    void getUserById_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        User result = userService.getUserById(1L);
        assertEquals("test@gmail.com", result.getEmail());
    }

    @Test
    void getUserById_NotFound_ThrowsException() {
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> userService.getUserById(1L));
    }

    @Test
    void getUserByEmail_Success() {
        when(userRepository.findByEmailIgnoreCase("test@gmail.com")).thenReturn(Optional.of(sampleUser));
        User result = userService.getUserByEmail("TEST@GMAIL.COM");
        assertEquals(1L, result.getId());
    }

    @Test
    void updateUser_Success() {
        User updateData = new User();
        updateData.setName("Updated Name");
        updateData.setEmail("updated@gmail.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.existsByEmailIgnoreCase("updated@gmail.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);

        User result = userService.updateUser(1L, updateData);
        assertEquals("Updated Name", result.getName());
        assertEquals("updated@gmail.com", result.getEmail());
    }

    @Test
    void updateUser_DuplicateEmail_ThrowsException() {
        User updateData = new User();
        updateData.setEmail("existing@gmail.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.existsByEmailIgnoreCase("existing@gmail.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> userService.updateUser(1L, updateData));
    }

    @Test
    void updateCurrentUser_InvalidPassword_ThrowsException() {
        User updateData = new User();
        updateData.setPassword("newPassword");
        
        when(userRepository.findByEmailIgnoreCase("test@gmail.com")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("wrongPassword", "encodedPassword")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, 
            () -> userService.updateCurrentUser("test@gmail.com", updateData, "wrongPassword"));
    }

    @Test
    void getAllUsers_Success() {
        Page<User> page = new PageImpl<>(List.of(sampleUser));
        when(userRepository.findAll(any(PageRequest.class))).thenReturn(page);

        Page<User> result = userService.getAllUsers(0, 10);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void deleteUserById_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        
        User result = userService.deleteUserById(1L);
        
        assertNotNull(result);
        verify(userRepository).delete(sampleUser);
    }

    @Test
    void updateCurrentUser_Success() {
        User updateData = new User();
        updateData.setName("Updated");
        updateData.setPassword("newPass");

        when(userRepository.findByEmailIgnoreCase("test@gmail.com")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("oldPass", "encodedPassword")).thenReturn(true);
        when(passwordEncoder.encode("newPass")).thenReturn("encodedNew");
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);

        User result = userService.updateCurrentUser("test@gmail.com", updateData, "oldPass");
        assertEquals("Updated", sampleUser.getName());
        assertEquals("encodedNew", sampleUser.getPassword());
    }

    @Test
    void updateCurrentUser_nullPasswordUpdate_Success() {
        User updateData = new User();
        updateData.setName("Updated");

        when(userRepository.findByEmailIgnoreCase("test@gmail.com")).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);

        User result = userService.updateCurrentUser("test@gmail.com", updateData, null);
        assertEquals("Updated", sampleUser.getName());
    }

    @Test
    void deleteCurrentUser_Success() {
        when(userRepository.findByEmailIgnoreCase("test@gmail.com")).thenReturn(Optional.of(sampleUser));

        org.springframework.transaction.support.TransactionSynchronizationManager.initSynchronization();
        org.springframework.transaction.support.TransactionSynchronizationManager.setActualTransactionActive(true);

        User result = userService.deleteCurrentUser("test@gmail.com");

        verify(userRepository).delete(sampleUser);
        assertNotNull(result);

        // trigger afterCommit
        org.springframework.transaction.support.TransactionSynchronizationManager.getSynchronizations().get(0).afterCommit();
        verify(eventPublisher).publishUserDeletedEvent(any());

        org.springframework.transaction.support.TransactionSynchronizationManager.clearSynchronization();
        org.springframework.transaction.support.TransactionSynchronizationManager.setActualTransactionActive(false);
    }

    @Test
    void deleteUserById_withTransactionEvent_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));

        org.springframework.transaction.support.TransactionSynchronizationManager.initSynchronization();
        org.springframework.transaction.support.TransactionSynchronizationManager.setActualTransactionActive(true);

        User result = userService.deleteUserById(1L);

        verify(userRepository).delete(sampleUser);
        assertNotNull(result);

        // trigger afterCommit
        org.springframework.transaction.support.TransactionSynchronizationManager.getSynchronizations().get(0).afterCommit();
        verify(eventPublisher).publishUserDeletedEvent(any());

        org.springframework.transaction.support.TransactionSynchronizationManager.clearSynchronization();
        org.springframework.transaction.support.TransactionSynchronizationManager.setActualTransactionActive(false);
    }
}
