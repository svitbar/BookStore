package com.epam.rd.autocode.spring.project.dto.user;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UsernameUpdateDTO {
    @NotBlank(message = "{validation.required}")
    private String username;
}
