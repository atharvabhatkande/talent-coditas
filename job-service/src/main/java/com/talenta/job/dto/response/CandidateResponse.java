package com.talenta.job.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CandidateResponse {

    private UUID id;
    private UUID userId;
    private String highestEducation;
    private Long yearsOfExperience;
    private String profilePhoto;
    private String summary;
    private List<String> skills;
    private List<WorkExperienceResponse> workExperiences;
    private LocalDateTime createdAt;
}
