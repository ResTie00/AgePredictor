package com.project.agepredictor.dto;

import com.project.agepredictor.passwordValid.PasswordMatches;

@PasswordMatches
public interface PasswordConfirmable {
    String getPassword();
    String getPasswordConfirm();
}
