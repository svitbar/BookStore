package com.epam.rd.autocode.spring.project.dto.user;

import com.epam.rd.autocode.spring.project.utils.PasswordMatches;
import com.epam.rd.autocode.spring.project.utils.ValidPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@PasswordMatches
public class UserRegisterDTO {
    private Long id;
    @NotBlank(message = "{validation.required}")
    @Email(message = "Invalid email format")
    private String email;

    @ValidPassword
    @NotBlank(message = "{validation.required}")
    @Size(min = 8, message = "{validation.password.min}")
    private String password;

    @NotBlank(message = "{validation.required}")
    private String username;

    @NotBlank(message = "{validation.required}")
    private String confirmPassword;
}
