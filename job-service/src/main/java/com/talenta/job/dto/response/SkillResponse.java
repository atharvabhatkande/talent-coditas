package com.talenta.job.dto.response;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SkillResponse {

    private UUID id;
    private UUID candidateId;
    private String name;
}
