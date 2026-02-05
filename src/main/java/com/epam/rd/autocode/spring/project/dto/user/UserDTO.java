package com.epam.rd.autocode.spring.project.dto.user;

import com.epam.rd.autocode.spring.project.model.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private Long id;
    private String email;
    private String username;
//    private String firstname;
//    private String lastname;
//    private Role role;
}
