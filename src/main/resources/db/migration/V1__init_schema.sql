CREATE TABLE clients (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name            VARCHAR(255) NOT NULL UNIQUE,
    api_key_hash    VARCHAR(255) NOT NULL,
    api_key_prefix  VARCHAR(12)  NOT NULL,
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_clients_api_key_prefix ON clients (api_key_prefix);

CREATE TABLE servers (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    client_id       UUID         NOT NULL REFERENCES clients(id) ON DELETE CASCADE,
    hostname        VARCHAR(255) NOT NULL,
    ip_address      VARCHAR(45),
    os_type         VARCHAR(20),
    os_version      VARCHAR(100),
    agent_version   VARCHAR(50),
    first_seen_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    last_seen_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),

    CONSTRAINT uq_server_client_hostname UNIQUE (client_id, hostname)
);

CREATE INDEX idx_servers_client_id ON servers (client_id);
CREATE INDEX idx_servers_last_seen ON servers (last_seen_at);

CREATE TABLE snapshots (
    id                  BIGSERIAL PRIMARY KEY,
    server_id           UUID        NOT NULL REFERENCES servers(id) ON DELETE CASCADE,
    collected_at        TIMESTAMPTZ NOT NULL,
    received_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    uptime_seconds      BIGINT,
    cpu_usage_percent   DOUBLE PRECISION,
    cpu_cores           INTEGER,
    memory_total_bytes  BIGINT,
    memory_used_bytes   BIGINT,
    memory_free_bytes   BIGINT,
    disk_total_bytes    BIGINT,
    disk_used_bytes     BIGINT,
    disk_free_bytes     BIGINT,
    network_in_bytes    BIGINT,
    network_out_bytes   BIGINT,
    process_count       INTEGER,
    top_processes       JSONB,
    services_status     JSONB,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_snapshots_server_id ON snapshots (server_id);
CREATE INDEX idx_snapshots_collected_at ON snapshots (collected_at);
CREATE INDEX idx_snapshots_server_collected ON snapshots (server_id, collected_at DESC);

CREATE TABLE event_logs (
    id              BIGSERIAL PRIMARY KEY,
    server_id       UUID         NOT NULL REFERENCES servers(id) ON DELETE CASCADE,
    event_time      TIMESTAMPTZ  NOT NULL,
    received_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    source          VARCHAR(255),
    log_name        VARCHAR(100),
    level           VARCHAR(20)  NOT NULL,
    event_id        INTEGER,
    message         TEXT,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_event_logs_server_id ON event_logs (server_id);
CREATE INDEX idx_event_logs_event_time ON event_logs (event_time);
CREATE INDEX idx_event_logs_level ON event_logs (level);
CREATE INDEX idx_event_logs_server_time ON event_logs (server_id, event_time DESC);
