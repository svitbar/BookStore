package com.epam.rd.autocode.spring.project.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = {"user"})
@Table(name = "EMPLOYEE_PROFILES")
public class EmployeeProfile {

    @Id
    private Long id;

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private String phone;
    private LocalDate birthDate;

    public EmployeeProfile(User user, String phone, LocalDate birthDate) {
        this.user = user;
        this.phone = phone;
        this.birthDate = birthDate;
    }
}
