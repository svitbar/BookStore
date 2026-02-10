package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.user.EmployeeRegisterDTO;
import com.epam.rd.autocode.spring.project.dto.user.UpdatePasswordDTO;
import com.epam.rd.autocode.spring.project.dto.user.UserDTO;
import com.epam.rd.autocode.spring.project.dto.user.UserRegisterDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import com.epam.rd.autocode.spring.project.service.CartService;
import com.epam.rd.autocode.spring.project.service.ClientProfileService;
import com.epam.rd.autocode.spring.project.service.OrderService;
import com.epam.rd.autocode.spring.project.service.UserService;
import com.epam.rd.autocode.spring.project.utils.CookieUtils;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final ClientProfileService clientProfileService;
    private final CartService cartService;
    private final OrderService orderService;

    public UserServiceImpl(UserRepository userRepository, ModelMapper modelMapper, PasswordEncoder passwordEncoder, ClientProfileService clientProfileService, CartService cartService, OrderService orderService) {
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;
        this.passwordEncoder = passwordEncoder;
        this.clientProfileService = clientProfileService;
        this.cartService = cartService;
        this.orderService = orderService;
    }

    @Override
    @Transactional
    public UserDTO addUser(UserRegisterDTO user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new AlreadyExistException("User with email " + user.getEmail() + " already exists.");
        }

        if (userRepository.existsByUsername(user.getUsername())) {
            throw new AlreadyExistException("User with username " + user.getId() + " already exists.");
        }

        User entity = modelMapper.map(user, User.class);
        String encodedPassword = passwordEncoder.encode(user.getPassword());

        entity.setRole(Role.ROLE_CLIENT);
        entity.setPassword(encodedPassword);

        User savedUser = userRepository.save(entity);

        clientProfileService.createProfile(savedUser);
        cartService.createCart(savedUser);

        return modelMapper.map(savedUser, UserDTO.class);
    }

    @Override
    public UserDTO getUserByEmail(String email) {
        if (!userRepository.existsByEmail(email)) {
            throw new NotFoundException("User with email " + email + " doesn't exist.");
        }

        return modelMapper.map(userRepository.findByEmail(email), UserDTO.class);
    }

    @Override
    @Transactional
    public UserDTO updateUsername(Long id, String username) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User with id " + id + "doesn't exist"));

        if (!user.getUsername().equals(username) && userRepository.existsByUsername(username)) {
            throw new AlreadyExistException("User with username " + username + " already exists.");
        }

        user.setUsername(username);
        User updatedUser = userRepository.save(user);

        return modelMapper.map(updatedUser, UserDTO.class);
    }

    @Override
    @Transactional
    public void updatePassword(Long id, UpdatePasswordDTO updatePasswordDTO) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User with id " + id + "doesn't exist"));

        String encodedPassword = passwordEncoder.encode(updatePasswordDTO.getNewPassword());
        user.setPassword(encodedPassword);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User with id " + id + "doesn't exist"));

        if (user.getRole() == Role.ROLE_CLIENT) {
            clientProfileService.deleteProfile(id);
            cartService.deleteCart(id);
            orderService.deleteAllOrders(id);
        }

        userRepository.delete(user);
    }

    @Override
    public UserDTO registerEmployee(EmployeeRegisterDTO employeeDTO) {
        if (userRepository.existsByEmail(employeeDTO.getEmail())) {
            throw new AlreadyExistException("User with email " + employeeDTO.getEmail() + " already exists");
        }

        if (userRepository.existsByUsername(employeeDTO.getUsername())) {
            throw new AlreadyExistException("Username " + employeeDTO.getUsername() + " is already taken");
        }

        String encodedPassword = passwordEncoder.encode(employeeDTO.getPassword());

        User user = new User(
                employeeDTO.getEmail(),
                encodedPassword,
                employeeDTO.getUsername(),
                Role.ROLE_EMPLOYEE
        );

        User savedUser = userRepository.save(user);

        return modelMapper.map(savedUser, UserDTO.class);
    }

    @Override
    public Page<UserDTO> getAllEmployees(Pageable pageable) {
        return userRepository.findByRole(Role.ROLE_EMPLOYEE, pageable)
                .map(user -> modelMapper.map(user, UserDTO.class));
    }
}
