package com.talenta.job.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import static com.talenta.job.constants.ValidationConstants.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class JobRequest {

    @NotNull(message = NOT_NULL)
    @NotBlank(message = NOT_BLANK)
    private String title;

    @NotNull(message = NOT_NULL)
    @NotBlank(message = NOT_BLANK)
    private String description;

    private String requirements;
    private String department;
    private Long experienceRequired;
    private String jobRole;
}
