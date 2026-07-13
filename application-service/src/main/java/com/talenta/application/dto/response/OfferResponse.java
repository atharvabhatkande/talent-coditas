package com.talenta.application.dto.response;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OfferResponse {

    private UUID id;
    private UUID applicationId;
    private UUID offeredBy;
    private String comments;
    private String status;
    private Instant expiresAt;
}
