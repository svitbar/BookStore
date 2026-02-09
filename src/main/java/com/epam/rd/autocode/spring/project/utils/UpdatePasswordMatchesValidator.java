package com.epam.rd.autocode.spring.project.utils;

import com.epam.rd.autocode.spring.project.dto.user.UpdatePasswordDTO;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class UpdatePasswordMatchesValidator implements ConstraintValidator<UpdatePasswordMatches, UpdatePasswordDTO> {

    @Override
    public boolean isValid(UpdatePasswordDTO updatePasswordDTO, ConstraintValidatorContext context) {
        boolean isValid = updatePasswordDTO.getNewPassword() != null && updatePasswordDTO.getNewPassword().equals(updatePasswordDTO.getConfirmPassword());

        if (!isValid) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                    .addPropertyNode("confirmPassword")
                    .addConstraintViolation();
        }

        return isValid;
    }
}