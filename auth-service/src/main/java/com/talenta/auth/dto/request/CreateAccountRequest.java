package com.talenta.auth.dto.request;

import com.talenta.auth.enums.RoleType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import static com.talenta.auth.constants.ValidationConstants.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreateAccountRequest {

    @NotNull(message = NOT_NULL)
    @NotBlank(message = NOT_BLANK)
    @Email(message = EMAIL)
    private String email;

    @NotNull(message = NOT_NULL)
    @NotBlank(message = NOT_BLANK)
    private String firstName;

    @NotNull(message = NOT_NULL)
    @NotBlank(message = NOT_BLANK)
    private String lastName;

    @NotNull(message = NOT_NULL)
    private RoleType role;
}
