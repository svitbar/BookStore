package com.epam.rd.autocode.spring.project.utils;

import com.epam.rd.autocode.spring.project.dto.user.UserRegisterDTO;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordMatchesValidator implements ConstraintValidator<PasswordMatches, UserRegisterDTO> {
    @Override
    public boolean isValid(UserRegisterDTO user, ConstraintValidatorContext context) {
        boolean isValid = user.getPassword() != null && user.getPassword().equals(user.getConfirmPassword());

        if (!isValid) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                    .addPropertyNode("confirmPassword")
                    .addConstraintViolation();
        }

        return isValid;
    }
}
