package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.user.UpdatePasswordDTO;
import com.epam.rd.autocode.spring.project.dto.user.UserDTO;
import com.epam.rd.autocode.spring.project.dto.user.UserRegisterDTO;

public interface UserService {
    UserDTO addUser(UserRegisterDTO user);

    UserDTO getUserByEmail(String email);

    UserDTO updateUsername(Long id, String username);

    void updatePassword(Long id, UpdatePasswordDTO updatePasswordDTO);

    void deleteUser(Long id);
}
