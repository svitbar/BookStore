package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.dto.OrderSummaryDTO;
import com.epam.rd.autocode.spring.project.exception.CartEmptyException;
import com.epam.rd.autocode.spring.project.exception.NotEnoughMoneyException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.*;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.CartRepository;
import com.epam.rd.autocode.spring.project.repo.ClientProfileRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import com.epam.rd.autocode.spring.project.service.CartService;
import com.epam.rd.autocode.spring.project.service.OrderService;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final ModelMapper modelMapper;
    private final ClientProfileRepository clientProfileRepository;
    private final CartService cartService;

    public OrderServiceImpl(OrderRepository orderRepository, UserRepository userRepository, CartRepository cartRepository, ModelMapper modelMapper, ClientProfileRepository clientProfileRepository, CartService cartService) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.modelMapper = modelMapper;
        this.clientProfileRepository = clientProfileRepository;
        this.cartService = cartService;
    }

    @Override
    @Transactional
    public OrderDTO createOrder(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User with id " + userId + "doesn't exist"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Cart for user with id " + user.getId() + "doesn't exist"));

        if (cart.getItems().isEmpty()) {
            throw new CartEmptyException("Cannot Create an order with an empty cart");
        }

        ClientProfile clientProfile = clientProfileRepository.findById(user.getId())
                .orElseThrow(() -> new NotFoundException("Client profile for user with id " + user.getId() + "doesn't exist"));

        if (clientProfile.getBalance().compareTo(cart.getTotalPrice()) < 0) {
            throw new NotEnoughMoneyException("Not enough money on balance to create an order");
        }

        Order order = new Order(user, cart.getTotalPrice());

        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = new OrderItem(
                    order,
                    cartItem.getBook(),
                    cartItem.getQuantity()
            );
            order.addItem(orderItem);
        }

        clientProfile.setBalance(clientProfile.getBalance().subtract(cart.getTotalPrice()));
        clientProfileRepository.save(clientProfile);

        Order savedOrder = orderRepository.save(order);
        cartService.clearCart(userId);

        return modelMapper.map(savedOrder, OrderDTO.class);
    }

    @Override
    public Page<OrderSummaryDTO> getAllOrdersByClientId(Long clientId, Pageable pageable) {
        return orderRepository.findByClientId(clientId, pageable)
                .map(entity -> modelMapper.map(entity, OrderSummaryDTO.class));
    }

    @Override
    public Page<OrderSummaryDTO> getAllOrdersByEmployeeId(Long employeeId, Pageable pageable) {
        return orderRepository.findByEmployeeId(employeeId, pageable)
                .map(entity -> modelMapper.map(entity, OrderSummaryDTO.class));
    }

    @Override
    public OrderDTO getOrderById(Long id, Long userId) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order with id " + id + " not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User with id " + userId + "doesn't exist"));

        boolean isOwner = order.getClient().getId().equals(user.getId());
        boolean isStaff = user.getRole() == Role.ROLE_EMPLOYEE;

        if (!isOwner && !isStaff) {
            throw new AccessDeniedException("You do not have permission to view this order");
        }

        return modelMapper.map(order, OrderDTO.class);
    }

    @Override
    @Transactional
    public void deleteAllOrders(Long userId) {
        orderRepository.deleteAllByClientId(userId);
    }

    @Override
    @Transactional
    public void updateOrderStatus(Long orderId, OrderStatus status, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order with id " + orderId + " not found"));

        if (order.getEmployee() == null || !Objects.equals(order.getEmployee().getId(), userId)) {
            throw new IllegalArgumentException("You are not assigned to this order");
        }

        if (order.getOrderStatus() == OrderStatus.DELIVERED || order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Cannot change status of " + order.getOrderStatus() + " order");
        }

        if (status == OrderStatus.CANCELLED) {
            ClientProfile clientProfile = clientProfileRepository.findById(order.getClient().getId())
                    .orElseThrow(() -> new NotFoundException("Client profile with id " + userId + " not found"));

            clientProfile.setBalance(clientProfile.getBalance().add(order.getTotalPrice()));
            clientProfileRepository.save(clientProfile);
        }

        order.setOrderStatus(status);
        orderRepository.save(order);
    }

    @Override
    public Page<OrderSummaryDTO> getUnassignedOrders(Pageable pageable) {
        return orderRepository.findAllByOrderStatusAndEmployeeIsNull(OrderStatus.PENDING, pageable)
                .map(order -> modelMapper.map(order, OrderSummaryDTO.class));
    }

    @Override
    @Transactional
    public void assignOrderToEmployee(Long orderId, Long employeeId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order with id " + orderId + " not found"));

        User employee = userRepository.findById(employeeId)
                .orElseThrow(() -> new NotFoundException("Employee not found"));

        if (employee.getRole() != Role.ROLE_EMPLOYEE && employee.getRole() != Role.ROLE_ADMIN) {
            throw new IllegalArgumentException("User is not an employee");
        }

        order.setEmployee(employee);
        order.setOrderStatus(OrderStatus.CONFIRMED);

        orderRepository.save(order);
    }
}
