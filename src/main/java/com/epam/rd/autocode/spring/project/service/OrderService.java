package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.dto.OrderSummaryDTO;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {

    OrderDTO createOrder(Long userId);

    Page<OrderSummaryDTO> getAllOrdersByClientId(Long clientId, Pageable pageable);

    Page<OrderSummaryDTO> getAllOrdersByEmployeeId(Long employeeId, Pageable pageable);

    OrderDTO getOrderById(Long id, Long userId);

    void deleteAllOrders(Long userId);

    void updateOrderStatus(Long orderId, OrderStatus status, Long userId);

    Page<OrderSummaryDTO> getUnassignedOrders(Pageable pageable);

    void assignOrderToEmployee(Long orderId, Long employeeId);
}
