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
@Table(name = "recruiter")
public class Recruiter extends Audit {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "user_id", unique = true, nullable = false, columnDefinition = "uuid")
    private UUID userId;

    @Column(name = "company_name")
    private String companyName;

    @Column(name = "company_description", length = 3000)
    private String companyDescription;
}
