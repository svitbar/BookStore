package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.user.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.user.ClientSummaryDTO;
import com.epam.rd.autocode.spring.project.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface ClientProfileService {
    ClientDTO createProfile(User user);

    ClientDTO getClientByEmail(String email);

    ClientDTO addBalance(Long userId, BigDecimal amount);

    void deleteProfile(Long id);

    Page<ClientSummaryDTO> getAllClients(Pageable pageable);

    void toggleBlockState(Long clientId);
}
