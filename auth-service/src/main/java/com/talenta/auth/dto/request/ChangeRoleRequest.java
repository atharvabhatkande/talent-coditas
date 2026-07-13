package com.talenta.auth.dto.request;

import com.talenta.auth.enums.RoleType;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import static com.talenta.auth.constants.ValidationConstants.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ChangeRoleRequest {

    @NotNull(message = NOT_NULL)
    private RoleType role;
}
