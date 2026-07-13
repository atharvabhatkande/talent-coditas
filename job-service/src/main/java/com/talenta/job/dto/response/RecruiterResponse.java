package com.talenta.job.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RecruiterResponse {

    private UUID id;
    private UUID userId;
    private String companyName;
    private String companyDescription;
    private LocalDateTime createdAt;
}
