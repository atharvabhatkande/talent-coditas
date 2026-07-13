CREATE TABLE account
(
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email      VARCHAR(255) NOT NULL UNIQUE,
    role       VARCHAR(50)  NOT NULL,
    first_name VARCHAR(100),
    last_name  VARCHAR(100),
    is_active  BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITHOUT TIME ZONE,
    updated_at TIMESTAMP WITHOUT TIME ZONE
);

CREATE TABLE otp_code
(
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email      VARCHAR(255) NOT NULL,
    code       VARCHAR(10)  NOT NULL,
    expires_at TIMESTAMP WITHOUT TIME ZONE,
    used       BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITHOUT TIME ZONE,
    updated_at TIMESTAMP WITHOUT TIME ZONE
);

CREATE TABLE refresh_token
(
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    token_hash VARCHAR(64)  NOT NULL UNIQUE,
    user_id    UUID         NOT NULL,
    expires_at TIMESTAMP WITHOUT TIME ZONE,
    revoked    BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITHOUT TIME ZONE,
    updated_at TIMESTAMP WITHOUT TIME ZONE,
    CONSTRAINT fk_refresh_token_account FOREIGN KEY (user_id) REFERENCES account (id)
);

CREATE INDEX idx_account_email ON account (email);
CREATE INDEX idx_otp_code_email ON otp_code (email);
CREATE INDEX idx_refresh_token_user_id ON refresh_token (user_id);
