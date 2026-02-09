package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.exception.AccountBlockedException;
import com.epam.rd.autocode.spring.project.model.ClientProfile;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.model.UserInfoDetails;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.ClientProfileRepository;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;
    private final ClientProfileRepository clientProfileRepository;

    public UserDetailsServiceImpl(UserRepository userRepository, ClientProfileRepository clientProfileRepository) {
        this.userRepository = userRepository;
        this.clientProfileRepository = clientProfileRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        ClientProfile clientProfile = null;
        if (user.getRole() == Role.ROLE_CLIENT) {
            clientProfile = clientProfileRepository.findById(user.getId()).orElse(null);

            if (clientProfile != null && clientProfile.isBlocked()) {
                throw new AccountBlockedException("Account is blocked. Please contact support.");
            }
        }

        return new UserInfoDetails(user, clientProfile);
    }
}
