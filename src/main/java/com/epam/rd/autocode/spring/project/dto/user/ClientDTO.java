package com.epam.rd.autocode.spring.project.dto.user;

import com.epam.rd.autocode.spring.project.model.User;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ClientDTO {
    private User user;
    private BigDecimal balance;
    private boolean blocked;
}
