package com.epam.rd.autocode.spring.project.service;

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
import com.epam.rd.autocode.spring.project.service.impl.OrderServiceImpl;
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
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CartRepository cartRepository;
    @Mock
    private ClientProfileRepository clientProfileRepository;
    @Mock
    private CartService cartService;
    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    private User client;
    private User employee;
    private Cart cart;
    private CartItem cartItem;
    private Book book;
    private ClientProfile clientProfile;
    private Order order;
    private OrderDTO orderDTO;
    private OrderSummaryDTO orderSummaryDTO;

    @BeforeEach
    void setUp() {
        client = new User();
        client.setId(1L);
        client.setEmail("client@example.com");
        client.setUsername("client");
        client.setRole(Role.ROLE_CLIENT);

        employee = new User();
        employee.setId(2L);
        employee.setEmail("employee@example.com");
        employee.setUsername("employee");
        employee.setRole(Role.ROLE_EMPLOYEE);

        book = new Book();
        book.setId(1L);
        book.setName("Test Book");
        book.setPrice(new BigDecimal("29.99"));

        cart = new Cart(client);
        cart.setId(1L);
        cart.setItems(new ArrayList<>());

        cartItem = new CartItem(cart, book);
        cartItem.setId(1L);
        cartItem.setQuantity(2);
        cart.getItems().add(cartItem);

        clientProfile = new ClientProfile(client);
        clientProfile.setBalance(new BigDecimal("100.00"));
        clientProfile.setBlocked(false);

        order = new Order(client, new BigDecimal("59.98"));
        order.setId(1L);
        order.setOrderDate(LocalDateTime.now());
        order.setOrderStatus(OrderStatus.PENDING);

        orderDTO = new OrderDTO();
        orderDTO.setId(1L);
        orderDTO.setTotalPrice(new BigDecimal("59.98"));
        orderDTO.setStatus(OrderStatus.PENDING);

        orderSummaryDTO = new OrderSummaryDTO();
        orderSummaryDTO.setId(1L);
        orderSummaryDTO.setTotalPrice(new BigDecimal("59.98"));
        orderSummaryDTO.setStatus(OrderStatus.PENDING);
    }

    @Test
    void createOrder_Success_ReturnsOrderDTO() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(client));
        when(cartRepository.findByUser(client)).thenReturn(Optional.of(cart));
        when(clientProfileRepository.findById(1L)).thenReturn(Optional.of(clientProfile));
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(modelMapper.map(order, OrderDTO.class)).thenReturn(orderDTO);
        doNothing().when(cartService).clearCart(1L);

        OrderDTO result = orderService.createOrder(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(new BigDecimal("59.98"), result.getTotalPrice());

        verify(userRepository, times(1)).findById(1L);
        verify(cartRepository, times(1)).findByUser(client);
        verify(clientProfileRepository, times(1)).findById(1L);
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(cartService, times(1)).clearCart(1L);
    }

    @Test
    void createOrder_UserNotFound_ThrowsNotFoundException() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            orderService.createOrder(999L);
        });

        assertEquals("User with id 999 doesn't exist", exception.getMessage());
        verify(userRepository, times(1)).findById(999L);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrder_CartNotFound_ThrowsNotFoundException() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(client));
        when(cartRepository.findByUser(client)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            orderService.createOrder(1L);
        });

        assertEquals("Cart for user with id 1 doesn't exist", exception.getMessage());
        verify(cartRepository, times(1)).findByUser(client);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrder_EmptyCart_ThrowsCartEmptyException() {
        cart.setItems(new ArrayList<>());

        when(userRepository.findById(1L)).thenReturn(Optional.of(client));
        when(cartRepository.findByUser(client)).thenReturn(Optional.of(cart));

        CartEmptyException exception = assertThrows(CartEmptyException.class, () -> {
            orderService.createOrder(1L);
        });

        assertEquals("Cannot Create an order with an empty cart", exception.getMessage());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrder_InsufficientBalance_ThrowsNotEnoughMoneyException() {
        clientProfile.setBalance(new BigDecimal("10.00"));

        when(userRepository.findById(1L)).thenReturn(Optional.of(client));
        when(cartRepository.findByUser(client)).thenReturn(Optional.of(cart));
        when(clientProfileRepository.findById(1L)).thenReturn(Optional.of(clientProfile));

        NotEnoughMoneyException exception = assertThrows(NotEnoughMoneyException.class, () -> {
            orderService.createOrder(1L);
        });

        assertEquals("Not enough money on balance to create an order", exception.getMessage());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrder_ClientProfileNotFound_ThrowsNotFoundException() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(client));
        when(cartRepository.findByUser(client)).thenReturn(Optional.of(cart));
        when(clientProfileRepository.findById(1L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            orderService.createOrder(1L);
        });

        assertEquals("Client profile for user with id 1 doesn't exist", exception.getMessage());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void getAllOrdersByClientId_Success_ReturnsPageOfOrders() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> orderPage = new PageImpl<>(Arrays.asList(order));

        when(orderRepository.findByClientId(1L, pageable)).thenReturn(orderPage);
        when(modelMapper.map(order, OrderSummaryDTO.class)).thenReturn(orderSummaryDTO);

        Page<OrderSummaryDTO> result = orderService.getAllOrdersByClientId(1L, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1L, result.getContent().get(0).getId());

        verify(orderRepository, times(1)).findByClientId(1L, pageable);
        verify(modelMapper, times(1)).map(order, OrderSummaryDTO.class);
    }

    @Test
    void getAllOrdersByEmployeeId_Success_ReturnsPageOfOrders() {
        Pageable pageable = PageRequest.of(0, 10);
        order.setEmployee(employee);
        Page<Order> orderPage = new PageImpl<>(Arrays.asList(order));

        when(orderRepository.findByEmployeeId(2L, pageable)).thenReturn(orderPage);
        when(modelMapper.map(order, OrderSummaryDTO.class)).thenReturn(orderSummaryDTO);

        Page<OrderSummaryDTO> result = orderService.getAllOrdersByEmployeeId(2L, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());

        verify(orderRepository, times(1)).findByEmployeeId(2L, pageable);
    }

    @Test
    void getOrderById_AsOwner_Success() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(userRepository.findById(1L)).thenReturn(Optional.of(client));
        when(modelMapper.map(order, OrderDTO.class)).thenReturn(orderDTO);

        OrderDTO result = orderService.getOrderById(1L, 1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());

        verify(orderRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    void getOrderById_AsEmployee_Success() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(userRepository.findById(2L)).thenReturn(Optional.of(employee));
        when(modelMapper.map(order, OrderDTO.class)).thenReturn(orderDTO);

        OrderDTO result = orderService.getOrderById(1L, 2L);

        assertNotNull(result);

        verify(orderRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).findById(2L);
    }

    @Test
    void getOrderById_NotOwnerNorEmployee_ThrowsAccessDeniedException() {
        User otherClient = new User();
        otherClient.setId(3L);
        otherClient.setRole(Role.ROLE_CLIENT);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(userRepository.findById(3L)).thenReturn(Optional.of(otherClient));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class, () -> {
            orderService.getOrderById(1L, 3L);
        });

        assertEquals("You do not have permission to view this order", exception.getMessage());
    }

    @Test
    void getOrderById_OrderNotFound_ThrowsNotFoundException() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            orderService.getOrderById(999L, 1L);
        });

        assertEquals("Order with id 999 not found", exception.getMessage());
    }

    @Test
    void updateOrderStatus_Success() {
        order.setEmployee(employee);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenReturn(order);

        orderService.updateOrderStatus(1L, OrderStatus.PROCESSING, 2L);

        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, times(1)).save(order);
    }

    @Test
    void updateOrderStatus_ToCancelled_RefundsBalance() {
        order.setEmployee(employee);
        order.setOrderStatus(OrderStatus.CONFIRMED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(clientProfileRepository.findById(1L)).thenReturn(Optional.of(clientProfile));
        when(orderRepository.save(order)).thenReturn(order);

        BigDecimal initialBalance = clientProfile.getBalance();

        orderService.updateOrderStatus(1L, OrderStatus.CANCELLED, 2L);

        assertEquals(initialBalance.add(order.getTotalPrice()), clientProfile.getBalance());
        verify(clientProfileRepository, times(1)).save(clientProfile);
        verify(orderRepository, times(1)).save(order);
    }

    @Test
    void updateOrderStatus_OrderDelivered_ThrowsIllegalStateException() {
        order.setEmployee(employee);
        order.setOrderStatus(OrderStatus.DELIVERED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            orderService.updateOrderStatus(1L, OrderStatus.PROCESSING, 2L);
        });

        assertEquals("Cannot change status of DELIVERED order", exception.getMessage());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void updateOrderStatus_OrderCancelled_ThrowsIllegalStateException() {
        order.setEmployee(employee);
        order.setOrderStatus(OrderStatus.CANCELLED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            orderService.updateOrderStatus(1L, OrderStatus.PROCESSING, 2L);
        });

        assertEquals("Cannot change status of CANCELLED order", exception.getMessage());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void updateOrderStatus_NotAssignedEmployee_ThrowsIllegalArgumentException() {
        User otherEmployee = new User();
        otherEmployee.setId(3L);
        otherEmployee.setRole(Role.ROLE_EMPLOYEE);

        order.setEmployee(employee);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderService.updateOrderStatus(1L, OrderStatus.PROCESSING, 3L);
        });

        assertEquals("You are not assigned to this order", exception.getMessage());
    }

    @Test
    void updateOrderStatus_NoEmployeeAssigned_ThrowsIllegalArgumentException() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderService.updateOrderStatus(1L, OrderStatus.PROCESSING, 2L);
        });

        assertEquals("You are not assigned to this order", exception.getMessage());
    }

    @Test
    void getUnassignedOrders_Success_ReturnsPageOfOrders() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> orderPage = new PageImpl<>(Arrays.asList(order));

        when(orderRepository.findAllByOrderStatusAndEmployeeIsNull(OrderStatus.PENDING, pageable)).thenReturn(orderPage);
        when(modelMapper.map(order, OrderSummaryDTO.class)).thenReturn(orderSummaryDTO);

        Page<OrderSummaryDTO> result = orderService.getUnassignedOrders(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());

        verify(orderRepository, times(1)).findAllByOrderStatusAndEmployeeIsNull(OrderStatus.PENDING, pageable);
    }

    @Test
    void assignOrderToEmployee_Success() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(userRepository.findById(2L)).thenReturn(Optional.of(employee));
        when(orderRepository.save(order)).thenReturn(order);

        orderService.assignOrderToEmployee(1L, 2L);

        assertEquals(employee, order.getEmployee());
        assertEquals(OrderStatus.CONFIRMED, order.getOrderStatus());

        verify(orderRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).findById(2L);
        verify(orderRepository, times(1)).save(order);
    }

    @Test
    void assignOrderToEmployee_OrderNotFound_ThrowsNotFoundException() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            orderService.assignOrderToEmployee(999L, 2L);
        });

        assertEquals("Order with id 999 not found", exception.getMessage());
    }

    @Test
    void assignOrderToEmployee_EmployeeNotFound_ThrowsNotFoundException() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            orderService.assignOrderToEmployee(1L, 999L);
        });

        assertEquals("Employee not found", exception.getMessage());
    }

    @Test
    void assignOrderToEmployee_NotAnEmployee_ThrowsIllegalArgumentException() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(userRepository.findById(1L)).thenReturn(Optional.of(client)); // Client, not employee

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderService.assignOrderToEmployee(1L, 1L);
        });

        assertEquals("User is not an employee", exception.getMessage());
    }

    @Test
    void deleteAllOrders_Success() {
        doNothing().when(orderRepository).deleteAllByClientId(1L);

        orderService.deleteAllOrders(1L);
        verify(orderRepository, times(1)).deleteAllByClientId(1L);
    }
}
