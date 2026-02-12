package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.user.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.user.ClientSummaryDTO;
import com.epam.rd.autocode.spring.project.service.impl.ClientProfileServiceImpl;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.*;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.ClientProfileRepository;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ClientProfileServiceTest {
    @Mock
    private ClientProfileRepository clientProfileRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private ClientProfileServiceImpl clientProfileService;

    private User user;
    private ClientProfile clientProfile;
    private ClientDTO clientDTO;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("client@example.com");
        user.setUsername("client");
        user.setRole(Role.ROLE_CLIENT);

        clientProfile = new ClientProfile(user);
        clientProfile.setBalance(new BigDecimal("100.00"));
        clientProfile.setBlocked(false);

        clientDTO = new ClientDTO();
        clientDTO.setBalance(new BigDecimal("100.00"));
        clientDTO.setBlocked(false);
    }

    @Test
    void createProfile_Success_ReturnsClientDTO() {
        when(clientProfileRepository.save(any(ClientProfile.class))).thenReturn(clientProfile);
        when(modelMapper.map(clientProfile, ClientDTO.class)).thenReturn(clientDTO);

        ClientDTO result = clientProfileService.createProfile(user);

        assertNotNull(result);
        assertEquals(new BigDecimal("100.00"), result.getBalance());

        verify(clientProfileRepository, times(1)).save(any(ClientProfile.class));
        verify(modelMapper, times(1)).map(clientProfile, ClientDTO.class);
    }

    @Test
    void getClientByEmail_Success_ReturnsClientDTO() {
        when(userRepository.findByEmail("client@example.com")).thenReturn(Optional.of(user));
        when(clientProfileRepository.findById(1L)).thenReturn(Optional.of(clientProfile));
        when(modelMapper.map(clientProfile, ClientDTO.class)).thenReturn(clientDTO);

        ClientDTO result = clientProfileService.getClientByEmail("client@example.com");

        assertNotNull(result);
        assertEquals(new BigDecimal("100.00"), result.getBalance());

        verify(userRepository, times(1)).findByEmail("client@example.com");
        verify(clientProfileRepository, times(1)).findById(1L);
    }

    @Test
    void getClientByEmail_UserNotFound_ThrowsNotFoundException() {
        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            clientProfileService.getClientByEmail("nonexistent@example.com");
        });

        assertEquals("Client with email nonexistent@example.com not found", exception.getMessage());
    }

    @Test
    void getClientByEmail_NotAClient_ThrowsIllegalArgumentException() {
        user.setRole(Role.ROLE_EMPLOYEE);

        when(userRepository.findByEmail("employee@example.com")).thenReturn(Optional.of(user));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            clientProfileService.getClientByEmail("employee@example.com");
        });

        assertEquals("User is not a client", exception.getMessage());
    }

    @Test
    void getClientByEmail_ProfileNotFound_ThrowsNotFoundException() {
        when(userRepository.findByEmail("client@example.com")).thenReturn(Optional.of(user));
        when(clientProfileRepository.findById(1L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            clientProfileService.getClientByEmail("client@example.com");
        });

        assertEquals("Client profile with id 1 not found", exception.getMessage());
    }

    @Test
    void addBalance_Success_ReturnsUpdatedClientDTO() {
        BigDecimal amountToAdd = new BigDecimal("50.00");
        BigDecimal expectedBalance = new BigDecimal("150.00");

        when(clientProfileRepository.findById(1L)).thenReturn(Optional.of(clientProfile));
        when(clientProfileRepository.save(clientProfile)).thenReturn(clientProfile);
        when(modelMapper.map(clientProfile, ClientDTO.class)).thenReturn(clientDTO);

        ClientDTO result = clientProfileService.addBalance(1L, amountToAdd);

        assertNotNull(result);
        assertEquals(expectedBalance, clientProfile.getBalance());

        verify(clientProfileRepository, times(1)).findById(1L);
        verify(clientProfileRepository, times(1)).save(clientProfile);
    }

    @Test
    void addBalance_ProfileNotFound_ThrowsNotFoundException() {
        when(clientProfileRepository.findById(999L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            clientProfileService.addBalance(999L, new BigDecimal("50.00"));
        });

        assertEquals("Client profile with id 999 not found", exception.getMessage());
    }

    @Test
    void deleteProfile_Success() {
        when(clientProfileRepository.findById(1L)).thenReturn(Optional.of(clientProfile));
        doNothing().when(clientProfileRepository).delete(clientProfile);

        clientProfileService.deleteProfile(1L);

        verify(clientProfileRepository, times(1)).findById(1L);
        verify(clientProfileRepository, times(1)).delete(clientProfile);
    }

    @Test
    void deleteProfile_ProfileNotFound_ThrowsNotFoundException() {
        when(clientProfileRepository.findById(999L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            clientProfileService.deleteProfile(999L);
        });

        assertEquals("Client profile with id 999 not found", exception.getMessage());
    }

    @Test
    void getAllClients_Success_ReturnsPageOfClients() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<User> userPage = new PageImpl<>(Arrays.asList(user));

        when(userRepository.findByRole(Role.ROLE_CLIENT, pageable)).thenReturn(userPage);
        when(clientProfileRepository.findById(1L)).thenReturn(Optional.of(clientProfile));

        Page<ClientSummaryDTO> result = clientProfileService.getAllClients(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("client@example.com", result.getContent().get(0).getEmail());

        verify(userRepository, times(1)).findByRole(Role.ROLE_CLIENT, pageable);
    }

    @Test
    void toggleBlockState_Success_TogglesFromFalseToTrue() {
        when(clientProfileRepository.findById(1L)).thenReturn(Optional.of(clientProfile));
        when(clientProfileRepository.save(clientProfile)).thenReturn(clientProfile);

        clientProfileService.toggleBlockState(1L);

        assertTrue(clientProfile.isBlocked());

        verify(clientProfileRepository, times(1)).findById(1L);
        verify(clientProfileRepository, times(1)).save(clientProfile);
    }

    @Test
    void toggleBlockState_Success_TogglesFromTrueToFalse() {
        clientProfile.setBlocked(true);

        when(clientProfileRepository.findById(1L)).thenReturn(Optional.of(clientProfile));
        when(clientProfileRepository.save(clientProfile)).thenReturn(clientProfile);

        clientProfileService.toggleBlockState(1L);

        assertFalse(clientProfile.isBlocked());

        verify(clientProfileRepository, times(1)).save(clientProfile);
    }

    @Test
    void toggleBlockState_ProfileNotFound_ThrowsNotFoundException() {
        when(clientProfileRepository.findById(999L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            clientProfileService.toggleBlockState(999L);
        });

        assertEquals("Client profile with id 999 not found", exception.getMessage());
    }
}
