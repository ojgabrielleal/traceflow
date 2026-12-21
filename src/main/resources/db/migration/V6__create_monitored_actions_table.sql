CREATE TABLE monitored_actions (
    id BIGINT GENERATED ALWAYS AS IDENTITY,
    uuid UUID NOT NULL DEFAULT gen_random_uuid(),
    api_key_id UUID NOT NULL REFERENCES api_keys(uuid) ON DELETE CASCADE,
    name VARCHAR(120) NOT NULL,
    trigger_type VARCHAR(30) NOT NULL DEFAULT 'click',
    selector VARCHAR(500) NOT NULL,
    url_pattern VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_monitored_actions PRIMARY KEY (id),
    CONSTRAINT uq_monitored_actions_uuid UNIQUE (uuid)
);

CREATE INDEX idx_monitored_actions_api_key_id ON monitored_actions (api_key_id);
CREATE INDEX idx_monitored_actions_active ON monitored_actions (active);
