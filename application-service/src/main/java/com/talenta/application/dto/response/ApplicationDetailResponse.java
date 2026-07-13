package com.talenta.application.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ApplicationDetailResponse {

    private UUID id;
    private UUID candidateId;
    private UUID jobId;
    private String resumeUrl;
    private String resumeText;
    private String coverLetter;
    private String recruiterComment;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private OfferResponse offer;
}
