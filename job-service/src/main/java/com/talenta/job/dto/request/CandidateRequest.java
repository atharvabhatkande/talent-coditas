package com.talenta.job.dto.request;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CandidateRequest {

    private String highestEducation;
    private Long yearsOfExperience;
    private String profilePhoto;
    private String summary;
}
