package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.service.impl.UserDetailsServiceImpl;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import com.epam.rd.autocode.spring.project.model.*;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.ClientProfileRepository;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserDetailsServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private ClientProfileRepository clientProfileRepository;

    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    private User clientUser;
    private User employeeUser;
    private ClientProfile clientProfile;

    @BeforeEach
    void setUp() {
        clientUser = new User();
        clientUser.setId(1L);
        clientUser.setEmail("client@example.com");
        clientUser.setUsername("client");
        clientUser.setPassword("encodedPassword");
        clientUser.setRole(Role.ROLE_CLIENT);

        employeeUser = new User();
        employeeUser.setId(2L);
        employeeUser.setEmail("employee@example.com");
        employeeUser.setUsername("employee");
        employeeUser.setPassword("encodedPassword");
        employeeUser.setRole(Role.ROLE_EMPLOYEE);

        clientProfile = new ClientProfile(clientUser);
        clientProfile.setBalance(new BigDecimal("100.00"));
        clientProfile.setBlocked(false);
    }

    @Test
    void loadUserByUsername_Client_Success_ReturnsUserDetails() {
        when(userRepository.findByEmail("client@example.com")).thenReturn(Optional.of(clientUser));
        when(clientProfileRepository.findById(1L)).thenReturn(Optional.of(clientProfile));

        UserDetails result = userDetailsService.loadUserByUsername("client@example.com");

        assertNotNull(result);
        assertInstanceOf(UserInfoDetails.class, result);
        assertEquals("client@example.com", result.getUsername());
        assertTrue(result.isAccountNonLocked());

        verify(userRepository, times(1)).findByEmail("client@example.com");
        verify(clientProfileRepository, times(1)).findById(1L);
    }

    @Test
    void loadUserByUsername_BlockedClient_ReturnsLockedAccount() {
        clientProfile.setBlocked(true);

        when(userRepository.findByEmail("client@example.com")).thenReturn(Optional.of(clientUser));
        when(clientProfileRepository.findById(1L)).thenReturn(Optional.of(clientProfile));

        UserDetails result = userDetailsService.loadUserByUsername("client@example.com");

        assertNotNull(result);
        assertFalse(result.isAccountNonLocked());

        verify(clientProfileRepository, times(1)).findById(1L);
    }

    @Test
    void loadUserByUsername_Employee_Success_ReturnsUserDetails() {
        when(userRepository.findByEmail("employee@example.com")).thenReturn(Optional.of(employeeUser));

        UserDetails result = userDetailsService.loadUserByUsername("employee@example.com");

        assertNotNull(result);
        assertEquals("employee@example.com", result.getUsername());
        assertTrue(result.isAccountNonLocked());

        verify(userRepository, times(1)).findByEmail("employee@example.com");
        verify(clientProfileRepository, never()).findById(any());
    }

    @Test
    void loadUserByUsername_UserNotFound_ThrowsUsernameNotFoundException() {
        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class, () -> {
            userDetailsService.loadUserByUsername("nonexistent@example.com");
        });

        assertEquals("User not found: nonexistent@example.com", exception.getMessage());
        verify(userRepository, times(1)).findByEmail("nonexistent@example.com");
    }

    @Test
    void loadUserByUsername_ClientWithNoProfile_Success() {
        when(userRepository.findByEmail("client@example.com")).thenReturn(Optional.of(clientUser));
        when(clientProfileRepository.findById(1L)).thenReturn(Optional.empty());

        UserDetails result = userDetailsService.loadUserByUsername("client@example.com");

        assertNotNull(result);
        assertTrue(result.isAccountNonLocked());

        verify(clientProfileRepository, times(1)).findById(1L);
    }
}
