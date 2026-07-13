package com.talenta.job.service;

import com.talenta.job.dto.request.RecruiterRequest;
import com.talenta.job.dto.response.RecruiterResponse;
import com.talenta.job.entity.Recruiter;
import com.talenta.job.exception.NotFoundException;
import com.talenta.job.mapper.JobMapper;
import com.talenta.job.repository.RecruiterRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

import static com.talenta.job.constants.JobConstants.RECRUITER;
import static com.talenta.job.constants.ExceptionConstants.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class RecruiterService {

    private final RecruiterRepository recruiterRepository;
    private final JobMapper jobMapper;

    @Transactional
    public RecruiterResponse upsertProfile(UUID userId, RecruiterRequest request) {
        Recruiter recruiter = recruiterRepository.findByUserId(userId)
                .orElse(Recruiter.builder().userId(userId).build());

        recruiter.setCompanyName(request.getCompanyName());
        recruiter.setCompanyDescription(request.getCompanyDescription());

        return jobMapper.toRecruiterResponse(recruiterRepository.save(recruiter));
    }

    public RecruiterResponse getProfile(UUID userId) {
        Recruiter recruiter = recruiterRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException(RECRUITER + NOT_FOUND));

        return jobMapper.toRecruiterResponse(recruiter);
    }
}
