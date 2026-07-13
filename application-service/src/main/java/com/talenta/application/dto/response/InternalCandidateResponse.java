package com.talenta.application.dto.response;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class InternalCandidateResponse {

    private UUID id;
    private UUID userId;
    private String education;
    private Long yearsOfExperience;
    private List<String> skills;
}
