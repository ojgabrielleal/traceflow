CREATE TABLE visitor_devices (
    id BIGINT GENERATED ALWAYS AS IDENTITY,
    uuid UUID NOT NULL DEFAULT gen_random_uuid(),
    device_token VARCHAR(255) NOT NULL,
    fingerprint_hash VARCHAR(64),
    user_id UUID,
    user_agent TEXT,
    language VARCHAR(20),
    timezone VARCHAR(64),
    screen_resolution VARCHAR(20),
    last_ip VARCHAR(45),
    last_location JSONB,
    first_seen_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    last_seen_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_visitor_devices PRIMARY KEY (id),
    CONSTRAINT uq_visitor_devices_uuid UNIQUE (uuid),
    CONSTRAINT uq_visitor_devices_device_token UNIQUE (device_token),
    CONSTRAINT fk_visitor_devices_user_id FOREIGN KEY (user_id) REFERENCES users (uuid)
);

CREATE INDEX idx_visitor_devices_fingerprint_hash ON visitor_devices (fingerprint_hash);
CREATE INDEX idx_visitor_devices_user_id ON visitor_devices (user_id);
