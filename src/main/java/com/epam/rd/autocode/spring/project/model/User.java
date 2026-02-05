package com.epam.rd.autocode.spring.project.model;

import com.epam.rd.autocode.spring.project.model.enums.Role;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@ToString
@Table(name = "USERS")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(unique = true, nullable = false)
    private String username;

//    @Column(nullable = false)
//    private String firstname;
//
//    @Column(nullable = false)
//    private String lastname;

    @Enumerated(EnumType.STRING)
    private Role role;

    //private boolean enabled = true;

    public User(
            String email,
            String password,
            String username,
//            String firstname,
//            String lastname,
            Role role
    ) {
        this.email = email;
        this.password = password;
        this.username = username;
//        this.firstname = firstname;
//        this.lastname = lastname;
        this.role = role;
    }
}
