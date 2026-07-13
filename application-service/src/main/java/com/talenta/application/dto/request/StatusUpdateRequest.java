package com.talenta.application.dto.request;

import com.talenta.application.enums.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import static com.talenta.application.constants.ValidationConstants.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StatusUpdateRequest {

    @NotNull(message = NOT_NULL)
    private ApplicationStatus status;

    private String comment;
}
