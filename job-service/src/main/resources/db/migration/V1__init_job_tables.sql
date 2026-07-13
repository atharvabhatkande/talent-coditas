CREATE TABLE candidate
(
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id             UUID UNIQUE NOT NULL,
    highest_education   VARCHAR(255),
    years_of_experience BIGINT,
    profile_photo       VARCHAR(500),
    summary             TEXT,
    created_at          TIMESTAMP WITHOUT TIME ZONE,
    updated_at          TIMESTAMP WITHOUT TIME ZONE
);

CREATE TABLE recruiter
(
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id             UUID UNIQUE NOT NULL,
    company_name        VARCHAR(255),
    company_description TEXT,
    created_at          TIMESTAMP WITHOUT TIME ZONE,
    updated_at          TIMESTAMP WITHOUT TIME ZONE
);

CREATE TABLE skill
(
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    candidate_id UUID        NOT NULL,
    name         VARCHAR(100) NOT NULL,
    created_at   TIMESTAMP WITHOUT TIME ZONE,
    updated_at   TIMESTAMP WITHOUT TIME ZONE,
    CONSTRAINT fk_skill_candidate FOREIGN KEY (candidate_id) REFERENCES candidate (id)
);

CREATE TABLE work_experience
(
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    candidate_id UUID NOT NULL,
    company      VARCHAR(255),
    position     VARCHAR(255),
    description  TEXT,
    start_date   DATE,
    end_date     DATE,
    is_current   BOOLEAN DEFAULT FALSE,
    created_at   TIMESTAMP WITHOUT TIME ZONE,
    updated_at   TIMESTAMP WITHOUT TIME ZONE,
    CONSTRAINT fk_work_experience_candidate FOREIGN KEY (candidate_id) REFERENCES candidate (id)
);

CREATE TABLE job
(
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title               VARCHAR(255) NOT NULL,
    description         TEXT         NOT NULL,
    requirements        TEXT,
    department          VARCHAR(255),
    created_by          UUID         NOT NULL,
    experience_required BIGINT,
    job_role            VARCHAR(255),
    is_open             BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP WITHOUT TIME ZONE,
    updated_at          TIMESTAMP WITHOUT TIME ZONE
);

CREATE INDEX idx_candidate_user_id ON candidate (user_id);
CREATE INDEX idx_recruiter_user_id ON recruiter (user_id);
CREATE INDEX idx_skill_candidate_id ON skill (candidate_id);
CREATE INDEX idx_work_experience_candidate_id ON work_experience (candidate_id);
CREATE INDEX idx_job_created_by ON job (created_by);
CREATE INDEX idx_job_is_open ON job (is_open);
