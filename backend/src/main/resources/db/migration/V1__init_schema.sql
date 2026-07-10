-- ShareARide initial schema.
-- UUID primary keys are generated application-side (Hibernate GenerationType.UUID);
-- columns are plain UUID NOT NULL PRIMARY KEY without a DB-side default.

CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE TABLE users (
    id                UUID PRIMARY KEY,
    google_sub        VARCHAR(255) NOT NULL UNIQUE,
    email             VARCHAR(320) NOT NULL UNIQUE,
    email_verified    BOOLEAN NOT NULL DEFAULT FALSE,
    display_name      VARCHAR(255) NOT NULL,
    avatar_url        VARCHAR(1024),
    preferred_locale  VARCHAR(2) NOT NULL DEFAULT 'EN'
        CHECK (preferred_locale IN ('DE', 'EN', 'IT', 'FR', 'ES', 'PT')),
    last_login_at     TIMESTAMPTZ,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE communities (
    id                  UUID PRIMARY KEY,
    name                VARCHAR(255) NOT NULL,
    slug                VARCHAR(255) NOT NULL UNIQUE,
    description         TEXT,
    visibility          VARCHAR(10) NOT NULL DEFAULT 'PRIVATE'
        CHECK (visibility IN ('PUBLIC', 'PRIVATE')),
    invite_code         VARCHAR(16) NOT NULL UNIQUE,
    created_by_user_id  UUID NOT NULL REFERENCES users (id),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_communities_visibility ON communities (visibility);

CREATE TABLE community_memberships (
    id             UUID PRIMARY KEY,
    community_id   UUID NOT NULL REFERENCES communities (id) ON DELETE CASCADE,
    user_id        UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    role           VARCHAR(10) NOT NULL CHECK (role IN ('OWNER', 'ADMIN', 'MEMBER')),
    joined_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (community_id, user_id)
);

CREATE INDEX idx_community_memberships_user ON community_memberships (user_id);

CREATE TABLE cities (
    id            UUID PRIMARY KEY,
    name          VARCHAR(255) NOT NULL,
    country       VARCHAR(2) NOT NULL CHECK (country IN ('CH', 'IT')),
    region        VARCHAR(255) NOT NULL,
    population    INTEGER,
    latitude      DOUBLE PRECISION,
    longitude     DOUBLE PRECISION,
    search_name   VARCHAR(255) NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_cities_search_name_trgm ON cities USING gin (search_name gin_trgm_ops);
CREATE INDEX idx_cities_country_population ON cities (country, population DESC);

CREATE TABLE ride_offers (
    id                    UUID PRIMARY KEY,
    community_id          UUID NOT NULL REFERENCES communities (id) ON DELETE CASCADE,
    driver_user_id        UUID NOT NULL REFERENCES users (id),
    origin_city_id        UUID NOT NULL REFERENCES cities (id),
    destination_city_id   UUID NOT NULL REFERENCES cities (id),
    departure_date        DATE NOT NULL,
    departure_time        TIME NOT NULL,
    seats_total           SMALLINT NOT NULL CHECK (seats_total > 0),
    seats_available       SMALLINT NOT NULL CHECK (seats_available >= 0),
    notes                 TEXT,
    status                VARCHAR(10) NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN ('ACTIVE', 'CANCELLED')),
    created_at            TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at            TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_ride_offers_filter
    ON ride_offers (community_id, origin_city_id, destination_city_id, departure_date);
CREATE INDEX idx_ride_offers_driver ON ride_offers (driver_user_id);

CREATE TABLE booking_requests (
    id                  UUID PRIMARY KEY,
    ride_offer_id       UUID NOT NULL REFERENCES ride_offers (id) ON DELETE CASCADE,
    requester_user_id   UUID NOT NULL REFERENCES users (id),
    seats_requested     SMALLINT NOT NULL DEFAULT 1 CHECK (seats_requested > 0),
    status              VARCHAR(10) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'ACCEPTED', 'DECLINED', 'CANCELLED')),
    responded_at        TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Only one PENDING request per (ride, requester) at a time; re-request allowed after
-- a prior request is declined/cancelled since those rows fall outside this partial index.
CREATE UNIQUE INDEX uq_booking_requests_pending
    ON booking_requests (ride_offer_id, requester_user_id)
    WHERE status = 'PENDING';

CREATE INDEX idx_booking_requests_ride ON booking_requests (ride_offer_id);
CREATE INDEX idx_booking_requests_requester ON booking_requests (requester_user_id);

CREATE TABLE message_threads (
    id                  UUID PRIMARY KEY,
    ride_offer_id       UUID NOT NULL REFERENCES ride_offers (id) ON DELETE CASCADE,
    initiator_user_id   UUID NOT NULL REFERENCES users (id),
    driver_user_id      UUID NOT NULL REFERENCES users (id),
    status              VARCHAR(10) NOT NULL DEFAULT 'OPEN'
        CHECK (status IN ('OPEN', 'ARCHIVED')),
    last_message_at     TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (ride_offer_id, initiator_user_id)
);

CREATE TABLE thread_participants (
    id             UUID PRIMARY KEY,
    thread_id      UUID NOT NULL REFERENCES message_threads (id) ON DELETE CASCADE,
    user_id        UUID NOT NULL REFERENCES users (id),
    last_read_at   TIMESTAMPTZ,
    UNIQUE (thread_id, user_id)
);

CREATE INDEX idx_thread_participants_user ON thread_participants (user_id);

CREATE TABLE messages (
    id               UUID PRIMARY KEY,
    thread_id        UUID NOT NULL REFERENCES message_threads (id) ON DELETE CASCADE,
    sender_user_id   UUID REFERENCES users (id),
    is_system        BOOLEAN NOT NULL DEFAULT FALSE,
    body             TEXT NOT NULL,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_messages_thread_created ON messages (thread_id, created_at);

CREATE TABLE notifications (
    id                   UUID PRIMARY KEY,
    recipient_user_id    UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    type                 VARCHAR(30) NOT NULL CHECK (type IN (
        'NEW_MESSAGE', 'BOOKING_REQUEST_RECEIVED', 'BOOKING_REQUEST_ACCEPTED',
        'BOOKING_REQUEST_DECLINED', 'NEW_MATCHING_RIDE_OFFER'
    )),
    reference_type       VARCHAR(20) NOT NULL CHECK (reference_type IN ('THREAD', 'RIDE_OFFER', 'BOOKING_REQUEST')),
    reference_id         UUID NOT NULL,
    payload              JSONB NOT NULL DEFAULT '{}',
    is_read              BOOLEAN NOT NULL DEFAULT FALSE,
    created_at           TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_notifications_recipient_unread
    ON notifications (recipient_user_id, is_read, created_at DESC);

CREATE TABLE saved_search_alerts (
    id                     UUID PRIMARY KEY,
    user_id                UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    community_id           UUID NOT NULL REFERENCES communities (id) ON DELETE CASCADE,
    origin_city_id         UUID REFERENCES cities (id),
    destination_city_id    UUID REFERENCES cities (id),
    ride_date              DATE,
    is_active              BOOLEAN NOT NULL DEFAULT TRUE,
    created_at             TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at             TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_saved_search_alerts_matching
    ON saved_search_alerts (community_id, is_active, origin_city_id, destination_city_id, ride_date);
CREATE INDEX idx_saved_search_alerts_user ON saved_search_alerts (user_id);
