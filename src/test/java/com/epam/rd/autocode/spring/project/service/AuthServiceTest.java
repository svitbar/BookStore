package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.auth.AuthRequestDTO;
import com.epam.rd.autocode.spring.project.dto.auth.AuthResponseDTO;
import com.epam.rd.autocode.spring.project.model.ClientProfile;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.model.UserInfoDetails;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.security.JwtService;
import com.epam.rd.autocode.spring.project.service.impl.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private AuthRequestDTO authRequestDTO;
    private UserDetails userDetails;
    private Authentication authentication;
    private User user;

    @BeforeEach
    void setUp() {
        authRequestDTO = new AuthRequestDTO();
        authRequestDTO.setEmail("test@example.com");
        authRequestDTO.setPassword("password123");

        user = new User();
        user.setId(1L);
        user.setEmail("user@example.com");
        user.setPassword("encodedPassword");
        user.setRole(Role.ROLE_CLIENT);

        userDetails = new UserInfoDetails(user, new ClientProfile());

        authentication = mock(Authentication.class);
    }

    @Test
    void authenticate_Success_ReturnsAuthResponseDTO() {
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(authenticationManager.authenticate(any())).thenReturn(authentication);

        String expectedAccessToken = "access.token.here";
        String expectedRefreshToken = "refresh.token.here";

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(jwtService.generateAccessToken(userDetails)).thenReturn(expectedAccessToken);
        when(jwtService.generateRefreshToken(userDetails)).thenReturn(expectedRefreshToken);

        AuthResponseDTO result = authService.authenticate(authRequestDTO);

        assertNotNull(result);
        assertEquals(expectedAccessToken, result.getAccessToken());
        assertEquals(expectedRefreshToken, result.getRefreshToken());

        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtService, times(1)).generateAccessToken(userDetails);
        verify(jwtService, times(1)).generateRefreshToken(userDetails);
    }

    @Test
    void authenticate_InvalidCredentials_ThrowsBadCredentialsException() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        assertThrows(BadCredentialsException.class, () -> {
            authService.authenticate(authRequestDTO);
        });

        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtService, never()).generateAccessToken(any());
        verify(jwtService, never()).generateRefreshToken(any());
    }

    @Test
    void authenticate_NullEmail_ThrowsException() {
        authRequestDTO.setEmail(null);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new IllegalArgumentException("Email cannot be null"));

        assertThrows(IllegalArgumentException.class, () -> {
            authService.authenticate(authRequestDTO);
        });
    }

    @Test
    void isValidRefreshToken_ValidToken_ReturnsTrue() {
        String validToken = "valid.refresh.token";
        when(jwtService.isValidRefreshToken(validToken)).thenReturn(true);

        boolean result = authService.isValidRefreshToken(validToken);

        assertTrue(result);
        verify(jwtService, times(1)).isValidRefreshToken(validToken);
    }

    @Test
    void isValidRefreshToken_InvalidToken_ReturnsFalse() {
        String invalidToken = "invalid.token";
        when(jwtService.isValidRefreshToken(invalidToken)).thenReturn(false);

        boolean result = authService.isValidRefreshToken(invalidToken);

        assertFalse(result);
        verify(jwtService, times(1)).isValidRefreshToken(invalidToken);
    }

    @Test
    void generateAccessTokenFromRefreshToken_ValidRefreshToken_ReturnsAccessToken() {
        String refreshToken = "valid.refresh.token";
        String expectedAccessToken = "new.access.token";

        when(jwtService.generateAccessTokenFromRefreshToken(refreshToken)).thenReturn(expectedAccessToken);

        String result = authService.generateAccessTokenFromRefreshToken(refreshToken);

        assertEquals(expectedAccessToken, result);
        verify(jwtService, times(1)).generateAccessTokenFromRefreshToken(refreshToken);
    }

    @Test
    void generateAccessTokenFromRefreshToken_NullToken_ReturnsNull() {
        when(jwtService.generateAccessTokenFromRefreshToken(null)).thenReturn(null);

        String result = authService.generateAccessTokenFromRefreshToken(null);

        assertNull(result);
        verify(jwtService, times(1)).generateAccessTokenFromRefreshToken(null);
    }
}
