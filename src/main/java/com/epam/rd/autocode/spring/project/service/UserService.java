package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.user.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    UserDTO addUser(UserRegisterDTO user);

    UserDTO getUserByEmail(String email);

    UserDTO updateUsername(Long id, String username);

    void updatePassword(Long id, UpdatePasswordDTO updatePasswordDTO);

    void deleteUser(Long id);

    UserDTO registerEmployee(EmployeeRegisterDTO employeeDTO);

    Page<UserDTO> getAllEmployees(Pageable pageable);
}
