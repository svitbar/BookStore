package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.dto.OrderSummaryDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface OrderService {

    OrderDTO createOrder(Long userId);

    Page<OrderSummaryDTO> getAllClientOrders(Long userId, Pageable pageable);

    OrderDTO getOrderById(Long id, Long userId);

    void deleteAllOrders(Long userId);
}
