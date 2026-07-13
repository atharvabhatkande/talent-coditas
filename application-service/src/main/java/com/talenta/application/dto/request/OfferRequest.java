package com.talenta.application.dto.request;

import lombok.*;

import jakarta.validation.constraints.Future;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OfferRequest {

    private String comments;
    @Future
    private Instant expiresAt;
}
