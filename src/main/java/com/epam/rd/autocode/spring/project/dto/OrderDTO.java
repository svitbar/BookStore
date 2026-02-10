package com.epam.rd.autocode.spring.project.dto;


import com.epam.rd.autocode.spring.project.dto.user.UserDTO;
import com.epam.rd.autocode.spring.project.model.OrderItem;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {
    private Long id;
    private UserDTO client;
    private UserDTO employee;
    private LocalDateTime orderDate;
    private BigDecimal totalPrice;
    private List<OrderItemDTO> orderItems;
    private OrderStatus status;
}
