CREATE TABLE trail (
    id                UUID          PRIMARY KEY,
    name              VARCHAR(255)  NOT NULL,
    difficulty        VARCHAR(32)   NOT NULL,
    hiking_permitted  BOOLEAN       NOT NULL,
    open_season_start TIMESTAMP(6),
    open_season_end   TIMESTAMP(6),
    starting_point    VARCHAR(512)
);

CREATE TABLE hiker (
    id                         UUID          PRIMARY KEY,
    email                      VARCHAR(255)  NOT NULL,
    invitation_code            VARCHAR(64)   NOT NULL,
    name                       VARCHAR(255)  NOT NULL,
    phone_number               VARCHAR(32)   NOT NULL,
    address                    VARCHAR(512)  NOT NULL,
    birth_date                 TIMESTAMP(6)  NOT NULL,
    emergency_contact_name     VARCHAR(255)  NOT NULL,
    emergency_contact_number   VARCHAR(32)   NOT NULL,
    skill_level                VARCHAR(32)   NOT NULL,
    membership_status          VARCHAR(32)   NOT NULL,
    organizer_level            VARCHAR(32)   NOT NULL,
    waiver_accepted            BOOLEAN       NOT NULL,
    waiver_accepted_date       TIMESTAMP(6)  NOT NULL,
    guardian_name              VARCHAR(255),
    certification_number       VARCHAR(64),
    certification_issue_date   TIMESTAMP(6),
    certification_expiry_date  TIMESTAMP(6),
    version                    BIGINT        NOT NULL DEFAULT 0,
    CONSTRAINT uk_hiker_email UNIQUE (email)
);

CREATE TABLE invitation_code (
    code              VARCHAR(64)   PRIMARY KEY,
    active            BOOLEAN       NOT NULL,
    created_at        TIMESTAMP(6)  NOT NULL,
    used_by_hiker_id  UUID          REFERENCES hiker (id),
    used_at           TIMESTAMP(6),
    version           BIGINT        NOT NULL DEFAULT 0
);

CREATE TABLE user_account (
    id             UUID          PRIMARY KEY,
    email          VARCHAR(255)  NOT NULL,
    password_hash  VARCHAR(100)  NOT NULL,
    hiker_id       UUID          REFERENCES hiker (id),
    status         VARCHAR(32)   NOT NULL,
    version        BIGINT        NOT NULL DEFAULT 0,
    CONSTRAINT uk_user_account_email UNIQUE (email),
    CONSTRAINT uk_user_account_hiker UNIQUE (hiker_id)
);

CREATE TABLE user_account_role (
    user_account_id  UUID         NOT NULL REFERENCES user_account (id) ON DELETE CASCADE,
    role             VARCHAR(32)  NOT NULL,
    PRIMARY KEY (user_account_id, role)
);

CREATE TABLE hike (
    id                     UUID           PRIMARY KEY,
    title                  VARCHAR(255)   NOT NULL,
    description            VARCHAR(4000)  NOT NULL,
    trail_id               UUID           NOT NULL,
    organizer_id           UUID           NOT NULL REFERENCES hiker (id),
    start_date_time        TIMESTAMP(6)   NOT NULL,
    duration_seconds       BIGINT         NOT NULL,
    capacity               INTEGER        NOT NULL CHECK (capacity > 0),
    registration_deadline  TIMESTAMP(6)   NOT NULL,
    status                 VARCHAR(32)    NOT NULL,
    version                BIGINT         NOT NULL DEFAULT 0
);

CREATE INDEX ix_hike_status_start ON hike (status, start_date_time);
CREATE INDEX ix_hike_status_deadline ON hike (status, registration_deadline);
CREATE INDEX ix_hike_trail_start ON hike (trail_id, start_date_time);

CREATE TABLE hike_participant (
    hike_id   UUID     NOT NULL REFERENCES hike (id) ON DELETE CASCADE,
    position  INTEGER  NOT NULL,
    hiker_id  UUID     NOT NULL,
    PRIMARY KEY (hike_id, position)
);

CREATE TABLE hike_waitlisted (
    hike_id   UUID     NOT NULL REFERENCES hike (id) ON DELETE CASCADE,
    position  INTEGER  NOT NULL,
    hiker_id  UUID     NOT NULL,
    PRIMARY KEY (hike_id, position)
);

CREATE TABLE sign_up (
    id            UUID          PRIMARY KEY,
    hike_id       UUID          NOT NULL REFERENCES hike (id),
    hiker_id      UUID          NOT NULL REFERENCES hiker (id),
    sign_up_time  TIMESTAMP(6)  NOT NULL,
    status        VARCHAR(32)   NOT NULL,
    version       BIGINT        NOT NULL DEFAULT 0
);

CREATE INDEX ix_sign_up_hike_status_time ON sign_up (hike_id, status, sign_up_time);
CREATE INDEX ix_sign_up_hiker ON sign_up (hiker_id);

CREATE TABLE domain_event (
    id           UUID                         PRIMARY KEY,
    event_type   VARCHAR(128)                 NOT NULL,
    occurred_at  TIMESTAMP(6) WITH TIME ZONE  NOT NULL,
    payload      VARCHAR(8000)                NOT NULL
);

CREATE INDEX ix_domain_event_type_time ON domain_event (event_type, occurred_at);
