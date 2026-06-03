package com.project.agepredictor.passwordValid;

import com.project.agepredictor.dto.PasswordConfirmable;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordMatchesValidator implements ConstraintValidator<PasswordMatches, PasswordConfirmable> {

    @Override
    public boolean isValid(PasswordConfirmable obj, ConstraintValidatorContext context) {
        if (obj.getPassword() == null || obj.getPasswordConfirm() == null) {
            return false;
        }

        boolean isValid = obj.getPassword().equals(obj.getPasswordConfirm());

        if (!isValid) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Пароли не совпадают")
                    .addPropertyNode("passwordConfirm")
                    .addConstraintViolation();
        }

        return isValid;
    }
}
