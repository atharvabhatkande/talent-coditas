package com.talenta.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
public class BootstrapAdminRequest {

    @NotBlank(message = NOT_BLANK)
    @Email(message = EMAIL)
    private String email;

    @NotBlank(message = NOT_BLANK)
    private String firstName;

    @NotBlank(message = NOT_BLANK)
    private String lastName;

    @NotBlank(message = NOT_BLANK)
    @Size(min = 12, max = 72, message = "Password must be between 12 and 72 characters")
    private String password;
}
