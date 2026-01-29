package com.epam.rd.autocode.spring.project.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = {"user"})
@Table(name = "CLIENT_PROFILES")
public class ClientProfile {
    @Id
    private Long id;

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(nullable = false)
    private boolean blocked = false;

    public ClientProfile(User user, BigDecimal balance) {
        this.user = user;
        this.balance = balance;
    }
}
