package com.talenta.job.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JobResponse {

    private UUID id;
    private String title;
    private String description;
    private String requirements;
    private String department;
    private UUID createdBy;
    private Long experienceRequired;
    private String jobRole;
    private boolean open;
    private LocalDateTime createdAt;
}
