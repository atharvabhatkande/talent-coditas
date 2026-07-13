package com.talenta.application.entity;

import com.talenta.application.enums.OfferStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "offer")
public class Offer extends Audit {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "application_id", unique = true, nullable = false, columnDefinition = "uuid")
    private UUID applicationId;

    @Column(name = "offered_by", nullable = false, columnDefinition = "uuid")
    private UUID offeredBy;

    @Column(name = "comments", columnDefinition = "TEXT")
    private String comments;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private OfferStatus status = OfferStatus.PENDING;

    @Column(name = "expires_at")
    private Instant expiresAt;
}
