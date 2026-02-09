package com.epam.rd.autocode.spring.project.dto.user;

import com.epam.rd.autocode.spring.project.utils.UpdatePasswordMatches;
import com.epam.rd.autocode.spring.project.utils.ValidPassword;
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
@UpdatePasswordMatches
public class UpdatePasswordDTO {
    @ValidPassword
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String newPassword;

    @NotBlank(message = "Please confirm your password")
    private String confirmPassword;
}
