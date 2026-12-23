CREATE TABLE example_notes (
    id           UUID PRIMARY KEY,
    title        VARCHAR(200) NOT NULL,
    price_minor  BIGINT       NOT NULL,
    currency     VARCHAR(3)   NOT NULL,
    is_deleted   BOOLEAN      NOT NULL DEFAULT false,
    created_at   TIMESTAMPTZ  NOT NULL,
    updated_at   TIMESTAMPTZ  NOT NULL
);
