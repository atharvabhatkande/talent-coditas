package com.talenta.job.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "candidate")
public class Candidate extends Audit {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "user_id", unique = true, nullable = false, columnDefinition = "uuid")
    private UUID userId;

    @Column(name = "highest_education")
    private String highestEducation;

    @Column(name = "years_of_experience")
    private Long yearsOfExperience;

    @Column(name = "profile_photo")
    private String profilePhoto;

    @Column(name = "summary", columnDefinition = "TEXT")
    private String summary;
}
