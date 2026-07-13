package com.talenta.application.dto.response;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class InternalJobResponse {

    private UUID id;
    private String title;
    private String requirements;
    private Long experienceRequired;
    private UUID createdBy;
    private boolean open;
}
