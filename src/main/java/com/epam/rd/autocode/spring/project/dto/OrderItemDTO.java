package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.dto.book.BookShortInfoDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemDTO {
    private Long id;
    private BookShortInfoDTO book;
    private Integer quantity;
    private BigDecimal subtotal;
}
