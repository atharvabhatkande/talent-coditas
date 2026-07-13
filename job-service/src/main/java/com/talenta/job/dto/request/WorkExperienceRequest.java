package com.talenta.job.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

import static com.talenta.job.constants.ValidationConstants.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class WorkExperienceRequest {

    @NotNull(message = NOT_NULL)
    @NotBlank(message = NOT_BLANK)
    private String company;

    @NotNull(message = NOT_NULL)
    @NotBlank(message = NOT_BLANK)
    private String position;

    private String description;

    @NotNull(message = NOT_NULL)
    private LocalDate startDate;

    private LocalDate endDate;

    private boolean current;
}
