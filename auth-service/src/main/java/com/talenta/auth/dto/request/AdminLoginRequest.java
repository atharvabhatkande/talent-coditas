package com.talenta.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import static com.talenta.auth.constants.ValidationConstants.EMAIL;
import static com.talenta.auth.constants.ValidationConstants.NOT_BLANK;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AdminLoginRequest {

    @NotBlank(message = NOT_BLANK)
    @Email(message = EMAIL)
    private String email;

    @NotBlank(message = NOT_BLANK)
    private String password;
}
