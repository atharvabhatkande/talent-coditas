package com.talenta.application.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

import static com.talenta.application.constants.ValidationConstants.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SubmitApplicationRequest {

    @NotNull(message = NOT_NULL)
    private UUID jobId;

    private String resumeUrl;

    private String resumeText;

    private String coverLetter;
}
