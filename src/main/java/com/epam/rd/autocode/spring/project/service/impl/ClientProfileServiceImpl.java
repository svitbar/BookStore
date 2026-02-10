package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.user.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.user.ClientSummaryDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.ClientProfile;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.ClientProfileRepository;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import com.epam.rd.autocode.spring.project.service.ClientProfileService;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional(readOnly = true)
public class ClientProfileServiceImpl implements ClientProfileService {

    private final ClientProfileRepository clientProfileRepository;
    private final ModelMapper modelMapper;
    private final UserRepository userRepository;

    public ClientProfileServiceImpl(ClientProfileRepository clientProfileRepository, ModelMapper modelMapper, UserRepository userRepository) {
        this.clientProfileRepository = clientProfileRepository;
        this.modelMapper = modelMapper;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public ClientDTO createProfile(User user) {
        ClientProfile clientProfile = new ClientProfile(user);
        ClientProfile savedProfile = clientProfileRepository.save(clientProfile);

        return modelMapper.map(savedProfile, ClientDTO.class);
    }

    @Override
    public ClientDTO getClientByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client with email " + email + " not found"));;

        if (user.getRole() != Role.ROLE_CLIENT) {
            throw new IllegalArgumentException("User is not a client");
        }

        ClientProfile client = clientProfileRepository.findById(user.getId())
                .orElseThrow(() -> new NotFoundException("Client profile with id " + user.getId() + " not found"));

        return modelMapper.map(client, ClientDTO.class);
    }

    @Override
    @Transactional
    public ClientDTO addBalance(Long userId, BigDecimal amount) {
        ClientProfile client = clientProfileRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Client profile with id " + userId + " not found"));

        BigDecimal newBalance = client.getBalance().add(amount);
        client.setBalance(newBalance);

        ClientProfile updatedClient = clientProfileRepository.save(client);

        return modelMapper.map(updatedClient, ClientDTO.class);
    }

    @Override
    @Transactional
    public void deleteProfile(Long id) {
        ClientProfile client = clientProfileRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Client profile with id " + id + " not found"));

        clientProfileRepository.delete(client);
    }

    @Override
    public Page<ClientSummaryDTO> getAllClients(Pageable pageable) {
        Page<User> users = userRepository.findByRole(Role.ROLE_CLIENT, pageable);

        return users.map(user -> {
            ClientProfile profile = clientProfileRepository.findById(user.getId())
                    .orElse(null);

            ClientSummaryDTO dto = new ClientSummaryDTO();
            dto.setId(user.getId());
            dto.setUsername(user.getUsername());
            dto.setEmail(user.getEmail());
            dto.setBlocked(profile.isBlocked());
            dto.setBalance(profile.getBalance());

            return dto;
        });
    }

    @Override
    @Transactional
    public void toggleBlockState(Long clientId) {
        ClientProfile client = clientProfileRepository.findById(clientId)
                .orElseThrow(() -> new NotFoundException("Client profile with id " + clientId + " not found"));

        client.setBlocked(!client.isBlocked());
        clientProfileRepository.save(client);
    }
}
