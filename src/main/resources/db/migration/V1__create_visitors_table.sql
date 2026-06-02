-- Enums
CREATE TYPE visit_type_enum AS ENUM (
    'GUEST', 'DELIVERY', 'SERVICE', 'OTHER'
);

CREATE TYPE visit_status_enum AS ENUM (
    'PENDING', 'APPROVED', 'REJECTED',
    'CHECK_IN', 'CHECK_OUT', 'COMPLETED'
);

-- Visitors table
CREATE TABLE IF NOT EXISTS visitors (
                                        id                      BIGSERIAL PRIMARY KEY,
                                        society_id              BIGINT NOT NULL,
                                        first_name              VARCHAR(50) NOT NULL,
    last_name               VARCHAR(50),
    phone_number            VARCHAR(15) NOT NULL,
    image_url               TEXT,
    vehicle_number          VARCHAR(20),
    visiting_flat_id        BIGINT NOT NULL,
    visit_type              visit_type_enum NOT NULL,
    reason_for_visit        TEXT,
    approved_by_user_id     BIGINT,
    approved_at             TIMESTAMP,
    checked_in_by_guard_id  BIGINT,
    in_time                 TIMESTAMP,
    expected_out_time       TIMESTAMP,
    checked_out_by_guard_id BIGINT,
    out_time                TIMESTAMP,
    status                  visit_status_enum DEFAULT 'PENDING',
    auto_checked_out        BOOLEAN DEFAULT FALSE,
    created_at              TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at              TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

-- Indexes for frequent queries
CREATE INDEX idx_visitors_phone       ON visitors(phone_number);
CREATE INDEX idx_visitors_society     ON visitors(society_id);
CREATE INDEX idx_visitors_flat        ON visitors(visiting_flat_id);
CREATE INDEX idx_visitors_status      ON visitors(status);
CREATE INDEX idx_visitors_in_out      ON visitors(in_time, out_time);
CREATE INDEX idx_visitors_expected    ON visitors(expected_out_time);
CREATE INDEX idx_visitors_phone_soc   ON visitors(phone_number, society_id);