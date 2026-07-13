package com.talenta.application.client;

import com.talenta.application.dto.response.ApplicationResponse;
import com.talenta.application.dto.response.InternalCandidateResponse;
import com.talenta.application.dto.response.InternalJobResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name = "job-service", url = "${app.job-url}")
public interface JobClient {

    @GetMapping("/internal/jobs/{id}")
    ApplicationResponse<InternalJobResponse> getJob(@PathVariable UUID id);

    @GetMapping("/internal/candidates/user/{userId}")
    ApplicationResponse<InternalCandidateResponse> getCandidateByUserId(@PathVariable UUID userId);

    @GetMapping("/internal/candidates/{id}")
    ApplicationResponse<InternalCandidateResponse> getCandidateById(@PathVariable UUID id);
}
