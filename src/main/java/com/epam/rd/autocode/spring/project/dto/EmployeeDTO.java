package com.epam.rd.autocode.spring.project.dto;

import java.time.LocalDate;

public class EmployeeDTO {
    private String email;
    private String password;
    private String name;
    private String phone;
    private LocalDate birthDate;

    public EmployeeDTO() {
    }

    public EmployeeDTO(String email, String password, String name, String phone, LocalDate birthDate) {
        this.email = email;
        this.password = password;
        this.name = name;
        this.phone = phone;
        this.birthDate = birthDate;
    }
}
