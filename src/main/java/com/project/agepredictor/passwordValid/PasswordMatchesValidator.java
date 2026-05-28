package com.project.agepredictor.passwordValid;

import com.project.agepredictor.dto.UserRequestDTO;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordMatchesValidator implements ConstraintValidator<PasswordMatches, Object> {
    @Override
    public boolean isValid(Object obj, ConstraintValidatorContext context) {

        UserRequestDTO dto = (UserRequestDTO) obj;

        if (dto.getPassword() == null || dto.getPasswordConfirm() == null) {
            return false;
        }

        boolean isValid = dto.getPassword().equals(dto.getPasswordConfirm());

        if (!isValid) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Пароли не совпадают")
                    .addPropertyNode("confirmPassword")
                    .addConstraintViolation();
        }

        return isValid;

    }
}
