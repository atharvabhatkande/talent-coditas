package com.talenta.application.mapper;

import com.talenta.application.dto.response.ApplicationDetailResponse;
import com.talenta.application.dto.response.OfferResponse;
import com.talenta.application.entity.Application;
import com.talenta.application.entity.Offer;
import org.springframework.stereotype.Component;

@Component
public class ApplicationMapper {

    public ApplicationDetailResponse toDetailResponse(Application app, Offer offer) {
        return ApplicationDetailResponse.builder()
                .id(app.getId())
                .candidateId(app.getCandidateId())
                .jobId(app.getJobId())
                .resumeUrl(app.getResumeUrl())
                .resumeText(app.getResumeText())
                .coverLetter(app.getCoverLetter())
                .recruiterComment(app.getRecruiterComment())
                .status(app.getStatus().name())
                .createdAt(app.getCreatedAt())
                .updatedAt(app.getUpdatedAt())
                .offer(offer != null ? toOfferResponse(offer) : null)
                .build();
    }

    public OfferResponse toOfferResponse(Offer offer) {
        return OfferResponse.builder()
                .id(offer.getId())
                .applicationId(offer.getApplicationId())
                .offeredBy(offer.getOfferedBy())
                .comments(offer.getComments())
                .status(offer.getStatus().name())
                .expiresAt(offer.getExpiresAt())
                .build();
    }
}
