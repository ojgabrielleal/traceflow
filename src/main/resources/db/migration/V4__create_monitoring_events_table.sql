CREATE TABLE monitoring_events (
    id BIGINT GENERATED ALWAYS AS IDENTITY,
    uuid UUID NOT NULL DEFAULT gen_random_uuid(),
    visitor_device_id UUID NOT NULL,
    session_id VARCHAR(255),
    event_type VARCHAR(100) NOT NULL,
    page_url TEXT,
    referrer TEXT,
    ip_address VARCHAR(45),
    location JSONB,
    request_data JSONB,
    occurred_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_monitoring_events PRIMARY KEY (id),
    CONSTRAINT uq_monitoring_events_uuid UNIQUE (uuid),
    CONSTRAINT fk_monitoring_events_visitor_device_id FOREIGN KEY (visitor_device_id) REFERENCES visitor_devices (uuid)
);

CREATE INDEX idx_monitoring_events_visitor_device_id ON monitoring_events (visitor_device_id);
CREATE INDEX idx_monitoring_events_event_type ON monitoring_events (event_type);
CREATE INDEX idx_monitoring_events_created_at ON monitoring_events (created_at);
