package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.user.ClientDTO;
import com.epam.rd.autocode.spring.project.model.User;

public interface ClientProfileService {
    ClientDTO createProfile(User user);

    ClientDTO getClientByEmail(String email);
}
