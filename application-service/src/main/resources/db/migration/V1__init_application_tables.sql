CREATE TABLE application (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    candidate_id UUID NOT NULL,
    job_id UUID NOT NULL,
    resume_url VARCHAR(500),
    resume_text TEXT,
    cover_letter TEXT,
    recruiter_comment TEXT,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP WITHOUT TIME ZONE,
    updated_at TIMESTAMP WITHOUT TIME ZONE,
    CONSTRAINT uq_application_candidate_job UNIQUE (candidate_id, job_id)
);

CREATE TABLE offer (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_id UUID NOT NULL UNIQUE,
    offered_by UUID NOT NULL,
    comments TEXT,
    status VARCHAR(50) NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITHOUT TIME ZONE,
    updated_at TIMESTAMP WITHOUT TIME ZONE,
    CONSTRAINT fk_offer_application FOREIGN KEY (application_id) REFERENCES application (id)
);

CREATE INDEX idx_application_candidate_id ON application (candidate_id);
CREATE INDEX idx_application_job_id ON application (job_id);
