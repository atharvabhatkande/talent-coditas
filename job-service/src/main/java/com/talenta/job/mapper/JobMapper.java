package com.talenta.job.mapper;

import com.talenta.job.dto.response.*;
import com.talenta.job.entity.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class JobMapper {

    public JobResponse toJobResponse(Job job) {
        return JobResponse.builder()
                .id(job.getId())
                .title(job.getTitle())
                .description(job.getDescription())
                .requirements(job.getRequirements())
                .department(job.getDepartment())
                .createdBy(job.getCreatedBy())
                .experienceRequired(job.getExperienceRequired())
                .jobRole(job.getJobRole())
                .open(job.isOpen())
                .createdAt(job.getCreatedAt())
                .build();
    }

    public InternalJobResponse toInternalJobResponse(Job job) {
        return InternalJobResponse.builder()
                .id(job.getId())
                .title(job.getTitle())
                .requirements(job.getRequirements())
                .experienceRequired(job.getExperienceRequired())
                .createdBy(job.getCreatedBy())
                .open(job.isOpen())
                .build();
    }

    public CandidateResponse toCandidateResponse(Candidate candidate, List<Skill> skills, List<WorkExperience> experiences) {
        return CandidateResponse.builder()
                .id(candidate.getId())
                .userId(candidate.getUserId())
                .highestEducation(candidate.getHighestEducation())
                .yearsOfExperience(candidate.getYearsOfExperience())
                .profilePhoto(candidate.getProfilePhoto())
                .summary(candidate.getSummary())
                .skills(skills.stream().map(Skill::getName).toList())
                .workExperiences(experiences.stream().map(this::toWorkExperienceResponse).toList())
                .createdAt(candidate.getCreatedAt())
                .build();
    }

    public InternalCandidateResponse toInternalCandidateResponse(Candidate candidate, List<Skill> skills) {
        return InternalCandidateResponse.builder()
                .id(candidate.getId())
                .userId(candidate.getUserId())
                .education(candidate.getHighestEducation())
                .yearsOfExperience(candidate.getYearsOfExperience())
                .skills(skills.stream().map(Skill::getName).toList())
                .build();
    }

    public RecruiterResponse toRecruiterResponse(Recruiter recruiter) {
        return RecruiterResponse.builder()
                .id(recruiter.getId())
                .userId(recruiter.getUserId())
                .companyName(recruiter.getCompanyName())
                .companyDescription(recruiter.getCompanyDescription())
                .createdAt(recruiter.getCreatedAt())
                .build();
    }

    public SkillResponse toSkillResponse(Skill skill) {
        return SkillResponse.builder()
                .id(skill.getId())
                .candidateId(skill.getCandidateId())
                .name(skill.getName())
                .build();
    }

    public WorkExperienceResponse toWorkExperienceResponse(WorkExperience we) {
        return WorkExperienceResponse.builder()
                .id(we.getId())
                .candidateId(we.getCandidateId())
                .company(we.getCompany())
                .position(we.getPosition())
                .description(we.getDescription())
                .startDate(we.getStartDate())
                .endDate(we.getEndDate())
                .current(we.isCurrent())
                .build();
    }
}
