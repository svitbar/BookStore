package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.user.EmployeeRegisterDTO;
import com.epam.rd.autocode.spring.project.dto.user.UpdatePasswordDTO;
import com.epam.rd.autocode.spring.project.dto.user.UserDTO;
import com.epam.rd.autocode.spring.project.dto.user.UserRegisterDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.*;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import com.epam.rd.autocode.spring.project.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private ModelMapper modelMapper;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private ClientProfileService clientProfileService;
    @Mock
    private CartService cartService;
    @Mock
    private OrderService orderService;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;
    private UserDTO userDTO;
    private UserRegisterDTO userRegisterDTO;
    private EmployeeRegisterDTO employeeRegisterDTO;
    private UpdatePasswordDTO updatePasswordDTO;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setUsername("testuser");
        user.setPassword("encodedPassword");
        user.setRole(Role.ROLE_CLIENT);

        userDTO = new UserDTO();
        userDTO.setId(1L);
        userDTO.setEmail("test@example.com");
        userDTO.setUsername("testuser");

        userRegisterDTO = new UserRegisterDTO();
        userRegisterDTO.setEmail("new@example.com");
        userRegisterDTO.setUsername("newuser");
        userRegisterDTO.setPassword("password123");
        userRegisterDTO.setConfirmPassword("password123");

        employeeRegisterDTO = new EmployeeRegisterDTO();
        employeeRegisterDTO.setEmail("employee@example.com");
        employeeRegisterDTO.setUsername("employee");
        employeeRegisterDTO.setPassword("password123");

        updatePasswordDTO = new UpdatePasswordDTO();
        updatePasswordDTO.setNewPassword("newPassword123");
        updatePasswordDTO.setConfirmPassword("newPassword123");
    }

    @Test
    void addUser_Success_ReturnsUserDTO() {
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(modelMapper.map(userRegisterDTO, User.class)).thenReturn(user);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(modelMapper.map(user, UserDTO.class)).thenReturn(userDTO);
        when(clientProfileService.createProfile(user)).thenReturn(any());

        UserDTO result = userService.addUser(userRegisterDTO);

        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());

        verify(userRepository, times(1)).existsByEmail("new@example.com");
        verify(userRepository, times(1)).existsByUsername("newuser");
        verify(passwordEncoder, times(1)).encode("password123");
        verify(userRepository, times(1)).save(any(User.class));
        verify(clientProfileService, times(1)).createProfile(user);
        verify(cartService, times(1)).createCart(user);
    }

    @Test
    void addUser_EmailExists_ThrowsAlreadyExistException() {
        when(userRepository.existsByEmail("new@example.com")).thenReturn(true);

        AlreadyExistException exception = assertThrows(AlreadyExistException.class, () -> {
            userService.addUser(userRegisterDTO);
        });

        assertEquals("User with email new@example.com already exists.", exception.getMessage());
        verify(userRepository, times(1)).existsByEmail("new@example.com");
        verify(userRepository, never()).save(any());
    }

    @Test
    void addUser_UsernameExists_ThrowsAlreadyExistException() {
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(userRepository.existsByUsername("newuser")).thenReturn(true);

        AlreadyExistException exception = assertThrows(AlreadyExistException.class, () -> {
            userService.addUser(userRegisterDTO);
        });

        assertTrue(exception.getMessage().contains("already exists"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void getUserByEmail_Success_ReturnsUserDTO() {
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(modelMapper.map(any(), eq(UserDTO.class))).thenReturn(userDTO);

        UserDTO result = userService.getUserByEmail("test@example.com");

        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());

        verify(userRepository, times(1)).existsByEmail("test@example.com");
        verify(userRepository, times(1)).findByEmail("test@example.com");
    }

    @Test
    void getUserByEmail_UserNotFound_ThrowsNotFoundException() {
        when(userRepository.existsByEmail("nonexistent@example.com")).thenReturn(false);

        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            userService.getUserByEmail("nonexistent@example.com");
        });

        assertEquals("User with email nonexistent@example.com doesn't exist.", exception.getMessage());
    }

    @Test
    void updateUsername_Success_ReturnsUpdatedUserDTO() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByUsername("newusername")).thenReturn(false);
        when(userRepository.save(user)).thenReturn(user);
        when(modelMapper.map(user, UserDTO.class)).thenReturn(userDTO);

        UserDTO result = userService.updateUsername(1L, "newusername");

        assertNotNull(result);

        verify(userRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).existsByUsername("newusername");
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void updateUsername_SameUsername_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        when(modelMapper.map(user, UserDTO.class)).thenReturn(userDTO);

        UserDTO result = userService.updateUsername(1L, "testuser");

        assertNotNull(result);

        verify(userRepository, times(1)).findById(1L);
        verify(userRepository, never()).existsByUsername(any());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void updateUsername_UserNotFound_ThrowsNotFoundException() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            userService.updateUsername(999L, "newusername");
        });

        assertEquals("User with id 999 doesn't exist", exception.getMessage());
    }

    @Test
    void updateUsername_UsernameAlreadyExists_ThrowsAlreadyExistException() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByUsername("existinguser")).thenReturn(true);

        AlreadyExistException exception = assertThrows(AlreadyExistException.class, () -> {
            userService.updateUsername(1L, "existinguser");
        });

        assertEquals("User with username existinguser already exists.", exception.getMessage());
    }

    @Test
    void updatePassword_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("newPassword123")).thenReturn("newEncodedPassword");
        when(userRepository.save(user)).thenReturn(user);

        userService.updatePassword(1L, updatePasswordDTO);

        verify(userRepository, times(1)).findById(1L);
        verify(passwordEncoder, times(1)).encode("newPassword123");
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void updatePassword_UserNotFound_ThrowsNotFoundException() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            userService.updatePassword(999L, updatePasswordDTO);
        });

        assertEquals("User with id 999 doesn't exist", exception.getMessage());
    }

    @Test
    void deleteUser_Client_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        doNothing().when(clientProfileService).deleteProfile(1L);
        doNothing().when(cartService).deleteCart(1L);
        doNothing().when(orderService).deleteAllOrders(1L);
        doNothing().when(userRepository).delete(user);

        userService.deleteUser(1L);

        verify(userRepository, times(1)).findById(1L);
        verify(clientProfileService, times(1)).deleteProfile(1L);
        verify(cartService, times(1)).deleteCart(1L);
        verify(orderService, times(1)).deleteAllOrders(1L);
        verify(userRepository, times(1)).delete(user);
    }

    @Test
    void deleteUser_Employee_Success() {
        user.setRole(Role.ROLE_EMPLOYEE);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        doNothing().when(userRepository).delete(user);

        userService.deleteUser(1L);

        verify(userRepository, times(1)).findById(1L);
        verify(clientProfileService, never()).deleteProfile(any());
        verify(cartService, never()).deleteCart(any());
        verify(orderService, never()).deleteAllOrders(any());
        verify(userRepository, times(1)).delete(user);
    }

    @Test
    void deleteUser_UserNotFound_ThrowsNotFoundException() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            userService.deleteUser(999L);
        });

        assertEquals("User with id 999 doesn't exist", exception.getMessage());
    }

    @Test
    void registerEmployee_Success_ReturnsUserDTO() {
        User employee = new User();
        employee.setId(2L);
        employee.setEmail("employee@example.com");
        employee.setUsername("employee");
        employee.setRole(Role.ROLE_EMPLOYEE);

        when(userRepository.existsByEmail("employee@example.com")).thenReturn(false);
        when(userRepository.existsByUsername("employee")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(employee);
        when(modelMapper.map(employee, UserDTO.class)).thenReturn(userDTO);

        UserDTO result = userService.registerEmployee(employeeRegisterDTO);

        assertNotNull(result);

        verify(userRepository, times(1)).existsByEmail("employee@example.com");
        verify(userRepository, times(1)).existsByUsername("employee");
        verify(passwordEncoder, times(1)).encode("password123");
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void registerEmployee_EmailExists_ThrowsAlreadyExistException() {
        when(userRepository.existsByEmail("employee@example.com")).thenReturn(true);

        AlreadyExistException exception = assertThrows(AlreadyExistException.class, () -> {
            userService.registerEmployee(employeeRegisterDTO);
        });

        assertEquals("User with email employee@example.com already exists", exception.getMessage());
    }

    @Test
    void registerEmployee_UsernameExists_ThrowsAlreadyExistException() {
        when(userRepository.existsByUsername("employee")).thenReturn(true);

        AlreadyExistException exception = assertThrows(AlreadyExistException.class, () -> {
            userService.registerEmployee(employeeRegisterDTO);
        });

        assertEquals("Username employee is already taken", exception.getMessage());
    }

    @Test
    void getAllEmployees_Success_ReturnsPageOfEmployees() {
        Pageable pageable = PageRequest.of(0, 10);
        user.setRole(Role.ROLE_EMPLOYEE);
        Page<User> userPage = new PageImpl<>(Arrays.asList(user));

        when(userRepository.findByRole(Role.ROLE_EMPLOYEE, pageable)).thenReturn(userPage);
        when(modelMapper.map(user, UserDTO.class)).thenReturn(userDTO);

        Page<UserDTO> result = userService.getAllEmployees(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());

        verify(userRepository, times(1)).findByRole(Role.ROLE_EMPLOYEE, pageable);
    }
}
