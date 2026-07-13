package com.talenta.job.service;

import com.talenta.job.dto.request.CandidateRequest;
import com.talenta.job.dto.request.SkillRequest;
import com.talenta.job.dto.request.WorkExperienceRequest;
import com.talenta.job.dto.response.CandidateResponse;
import com.talenta.job.dto.response.InternalCandidateResponse;
import com.talenta.job.dto.response.SkillResponse;
import com.talenta.job.dto.response.WorkExperienceResponse;
import com.talenta.job.entity.Candidate;
import com.talenta.job.entity.Skill;
import com.talenta.job.entity.WorkExperience;
import com.talenta.job.exception.NotFoundException;
import com.talenta.job.mapper.JobMapper;
import com.talenta.job.repository.CandidateRepository;
import com.talenta.job.repository.SkillRepository;
import com.talenta.job.repository.WorkExperienceRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

import static com.talenta.job.constants.JobConstants.*;
import static com.talenta.job.constants.ExceptionConstants.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class CandidateService {

    private final CandidateRepository candidateRepository;
    private final SkillRepository skillRepository;
    private final WorkExperienceRepository workExperienceRepository;
    private final JobMapper jobMapper;

    @Transactional
    public CandidateResponse upsertProfile(UUID userId, CandidateRequest request) {
        Candidate candidate = candidateRepository.findByUserId(userId)
                .orElse(Candidate.builder().userId(userId).build());

        candidate.setHighestEducation(request.getHighestEducation());
        candidate.setYearsOfExperience(request.getYearsOfExperience());
        candidate.setProfilePhoto(request.getProfilePhoto());
        candidate.setSummary(request.getSummary());

        candidate = candidateRepository.save(candidate);

        List<Skill> skills = skillRepository.findByCandidateId(candidate.getId());
        List<WorkExperience> experiences = workExperienceRepository.findByCandidateIdOrderByStartDateDesc(candidate.getId());

        return jobMapper.toCandidateResponse(candidate, skills, experiences);
    }

    @Transactional
    public SkillResponse addSkill(UUID userId, SkillRequest request) {
        Candidate candidate = candidateRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException(CREATE_CANDIDATE_FIRST));

        Skill skill = Skill.builder()
                .candidateId(candidate.getId())
                .name(request.getName())
                .build();

        return jobMapper.toSkillResponse(skillRepository.save(skill));
    }

    @Transactional
    public WorkExperienceResponse addWorkExperience(UUID userId, WorkExperienceRequest request) {
        Candidate candidate = candidateRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException(CREATE_CANDIDATE_FIRST));

        WorkExperience experience = WorkExperience.builder()
                .candidateId(candidate.getId())
                .company(request.getCompany())
                .position(request.getPosition())
                .description(request.getDescription())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .current(request.isCurrent())
                .build();

        return jobMapper.toWorkExperienceResponse(workExperienceRepository.save(experience));
    }

    public CandidateResponse getProfile(UUID userId) {
        Candidate candidate = candidateRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException(CANDIDATE + NOT_FOUND));

        List<Skill> skills = skillRepository.findByCandidateId(candidate.getId());
        List<WorkExperience> experiences = workExperienceRepository.findByCandidateIdOrderByStartDateDesc(candidate.getId());

        return jobMapper.toCandidateResponse(candidate, skills, experiences);
    }

    public InternalCandidateResponse getByUserId(UUID userId) {
        Candidate candidate = candidateRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException(CANDIDATE + NOT_FOUND));

        List<Skill> skills = skillRepository.findByCandidateId(candidate.getId());
        return jobMapper.toInternalCandidateResponse(candidate, skills);
    }

    public InternalCandidateResponse getById(UUID id) {
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(CANDIDATE + NOT_FOUND));

        List<Skill> skills = skillRepository.findByCandidateId(candidate.getId());
        return jobMapper.toInternalCandidateResponse(candidate, skills);
    }
}
