package com.epam.rd.autocode.spring.project.dto.user;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClientSummaryDTO {
    private Long id;
    private String username;
    private String email;
    private boolean blocked;
    private BigDecimal balance;
}
