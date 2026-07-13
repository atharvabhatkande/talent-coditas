package com.talenta.application.service;

import com.talenta.application.client.JobClient;
import com.talenta.application.dto.request.OfferRequest;
import com.talenta.application.dto.request.OfferRespondRequest;
import com.talenta.application.dto.request.StatusUpdateRequest;
import com.talenta.application.dto.request.SubmitApplicationRequest;
import com.talenta.application.dto.response.ApplicationDetailResponse;
import com.talenta.application.dto.response.InternalCandidateResponse;
import com.talenta.application.dto.response.InternalJobResponse;
import com.talenta.application.dto.response.OfferResponse;
import com.talenta.application.dto.response.SingleResponse;
import com.talenta.application.entity.Application;
import com.talenta.application.entity.Offer;
import com.talenta.application.enums.ApplicationStatus;
import com.talenta.application.enums.OfferStatus;
import com.talenta.application.exception.AlreadyExistException;
import com.talenta.application.exception.ForbiddenException;
import com.talenta.application.exception.NotFoundException;
import com.talenta.application.mapper.ApplicationMapper;
import com.talenta.application.repository.ApplicationRepository;
import com.talenta.application.repository.OfferRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.talenta.application.constants.ApplicationConstants.ALREADY_APPLIED;
import static com.talenta.application.constants.ApplicationConstants.APPLICATION_NOT_ACTIONABLE;
import static com.talenta.application.constants.ApplicationConstants.INVALID_STATUS_UPDATE;
import static com.talenta.application.constants.ApplicationConstants.NOT_JOB_OWNER;
import static com.talenta.application.constants.ApplicationConstants.NOT_YOUR_APPLICATION;
import static com.talenta.application.constants.ApplicationConstants.OFFER_ALREADY_ANSWERED;
import static com.talenta.application.constants.ApplicationConstants.OFFER_ALREADY_EXISTS;
import static com.talenta.application.constants.ApplicationConstants.OFFER_EXPIRED;
import static com.talenta.application.constants.ApplicationConstants.STATUS_UPDATED;

@Service
@RequiredArgsConstructor
public class ApplicationWorkflowService {

    private final ApplicationRepository applicationRepository;
    private final OfferRepository offerRepository;
    private final JobClient jobClient;
    private final ApplicationMapper applicationMapper;

    @Transactional
    public ApplicationDetailResponse submit(UUID userId, SubmitApplicationRequest request) {
        InternalCandidateResponse candidate = candidateFor(userId);
        InternalJobResponse job = jobFor(request.getJobId());

        if (!job.isOpen()) {
            throw new ForbiddenException("Applications are closed for this job");
        }

        if (applicationRepository.existsByCandidateIdAndJobId(candidate.getId(), job.getId())) {
            throw new AlreadyExistException(ALREADY_APPLIED);
        }

        Application application = Application.builder()
                .candidateId(candidate.getId())
                .jobId(job.getId())
                .resumeUrl(request.getResumeUrl())
                .resumeText(request.getResumeText())
                .coverLetter(request.getCoverLetter())
                .status(ApplicationStatus.RECRUITER_REVIEW)
                .build();

        return toDetail(applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public List<ApplicationDetailResponse> getForCandidate(UUID userId) {
        InternalCandidateResponse candidate = candidateFor(userId);
        return applicationRepository.findByCandidateIdOrderByCreatedAtDesc(candidate.getId()).stream()
                .map(this::toDetail)
                .toList();
    }

    @Transactional(readOnly = true)
    public ApplicationDetailResponse getById(UUID userId, String role, UUID applicationId) {
        Application application = application(applicationId);
        if ("ADMIN".equals(role)) {
            return toDetail(application);
        }
        if ("CANDIDATE".equals(role) && application.getCandidateId().equals(candidateFor(userId).getId())) {
            return toDetail(application);
        }
        if ("RECRUITER".equals(role) && jobFor(application.getJobId()).getCreatedBy().equals(userId)) {
            return toDetail(application);
        }
        throw new ForbiddenException(NOT_YOUR_APPLICATION);
    }

    @Transactional(readOnly = true)
    public List<ApplicationDetailResponse> getForRecruiterJob(UUID recruiterUserId, UUID jobId) {
        assertJobOwner(recruiterUserId, jobId);
        return applicationRepository.findByJobIdOrderByCreatedAtDesc(jobId).stream().map(this::toDetail).toList();
    }

    @Transactional(readOnly = true)
    public List<ApplicationDetailResponse> getAll() {
        return applicationRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toDetail).toList();
    }

    @Transactional
    public SingleResponse updateStatus(UUID recruiterUserId, UUID applicationId, StatusUpdateRequest request) {
        Application application = application(applicationId);
        assertJobOwner(recruiterUserId, application.getJobId());
        if (request.getStatus() != ApplicationStatus.INTERVIEW
                && request.getStatus() != ApplicationStatus.HOLD
                && request.getStatus() != ApplicationStatus.REJECTED) {
            throw new ForbiddenException(INVALID_STATUS_UPDATE);
        }
        if (isTerminal(application.getStatus())) {
            throw new ForbiddenException(APPLICATION_NOT_ACTIONABLE);
        }

        application.setStatus(request.getStatus());
        application.setRecruiterComment(request.getComment());
        applicationRepository.save(application);
        return SingleResponse.builder().message(STATUS_UPDATED).build();
    }

    @Transactional
    public OfferResponse createOffer(UUID recruiterUserId, UUID applicationId, OfferRequest request) {
        Application application = application(applicationId);
        assertJobOwner(recruiterUserId, application.getJobId());
        if (isTerminal(application.getStatus())) {
            throw new ForbiddenException(APPLICATION_NOT_ACTIONABLE);
        }
        if (offerRepository.findByApplicationId(applicationId).isPresent()) {
            throw new AlreadyExistException(OFFER_ALREADY_EXISTS);
        }

        Offer offer = Offer.builder()
                .applicationId(applicationId)
                .offeredBy(recruiterUserId)
                .comments(request.getComments())
                .expiresAt(request.getExpiresAt())
                .status(OfferStatus.PENDING)
                .build();
        application.setStatus(ApplicationStatus.OFFERED);
        applicationRepository.save(application);
        return applicationMapper.toOfferResponse(offerRepository.save(offer));
    }

    @Transactional
    public OfferResponse respondToOffer(UUID userId, UUID applicationId, OfferRespondRequest request) {
        Application application = application(applicationId);
        if (!application.getCandidateId().equals(candidateFor(userId).getId())) {
            throw new ForbiddenException(NOT_YOUR_APPLICATION);
        }
        Offer offer = offerRepository.findByApplicationId(applicationId)
                .orElseThrow(() -> new NotFoundException("Offer not found"));
        if (offer.getStatus() != OfferStatus.PENDING) {
            throw new ForbiddenException(OFFER_ALREADY_ANSWERED);
        }
        if (offer.getExpiresAt() != null && offer.getExpiresAt().isBefore(Instant.now())) {
            throw new ForbiddenException(OFFER_EXPIRED);
        }
        if (request.getStatus() != OfferStatus.ACCEPTED && request.getStatus() != OfferStatus.DECLINED) {
            throw new ForbiddenException("Offers may only be ACCEPTED or DECLINED");
        }

        offer.setStatus(request.getStatus());
        application.setStatus(request.getStatus() == OfferStatus.ACCEPTED
                ? ApplicationStatus.OFFER_ACCEPTED
                : ApplicationStatus.OFFER_DECLINED);
        applicationRepository.save(application);
        Offer savedOffer = offerRepository.save(offer);
        return applicationMapper.toOfferResponse(savedOffer);
    }

    private Application application(UUID applicationId) {
        return applicationRepository.findById(applicationId)
                .orElseThrow(() -> new NotFoundException("Application not found"));
    }

    private InternalCandidateResponse candidateFor(UUID userId) {
        return jobClient.getCandidateByUserId(userId).getData();
    }

    private InternalJobResponse jobFor(UUID jobId) {
        return jobClient.getJob(jobId).getData();
    }

    private void assertJobOwner(UUID recruiterUserId, UUID jobId) {
        if (!jobFor(jobId).getCreatedBy().equals(recruiterUserId)) {
            throw new ForbiddenException(NOT_JOB_OWNER);
        }
    }

    private ApplicationDetailResponse toDetail(Application application) {
        return applicationMapper.toDetailResponse(
                application, offerRepository.findByApplicationId(application.getId()).orElse(null));
    }

    private boolean isTerminal(ApplicationStatus status) {
        return status == ApplicationStatus.REJECTED
                || status == ApplicationStatus.OFFERED
                || status == ApplicationStatus.OFFER_ACCEPTED
                || status == ApplicationStatus.OFFER_DECLINED;
    }
}
