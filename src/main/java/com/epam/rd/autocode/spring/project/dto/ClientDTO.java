package com.epam.rd.autocode.spring.project.dto;

import java.math.BigDecimal;

public class ClientDTO{
    private String email;
    private String password;
    private String name;
    private BigDecimal balance;

    public ClientDTO() {
    }

    public ClientDTO(String email, String password, String name, BigDecimal balance) {
        this.email = email;
        this.password = password;
        this.name = name;
        this.balance = balance;
    }
}
