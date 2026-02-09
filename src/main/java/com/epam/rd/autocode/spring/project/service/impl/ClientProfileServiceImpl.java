package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.user.ClientDTO;
import com.epam.rd.autocode.spring.project.model.ClientProfile;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.repo.ClientProfileRepository;
import com.epam.rd.autocode.spring.project.service.ClientProfileService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClientProfileServiceImpl implements ClientProfileService {

    private final ClientProfileRepository clientProfileRepository;
    private final ModelMapper modelMapper;

    public ClientProfileServiceImpl(ClientProfileRepository clientProfileRepository, ModelMapper modelMapper) {
        this.clientProfileRepository = clientProfileRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    @Transactional
    public ClientDTO createProfile(User user) {
        ClientProfile clientProfile = new ClientProfile(user);
        ClientProfile savedProfile = clientProfileRepository.save(clientProfile);

        return modelMapper.map(savedProfile, ClientDTO.class);
    }
}
