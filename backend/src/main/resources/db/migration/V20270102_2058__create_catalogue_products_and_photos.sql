CREATE TABLE products (
    id                 UUID PRIMARY KEY,
    company_id         UUID          NOT NULL,
    name               VARCHAR(200)  NOT NULL,
    category           VARCHAR(200)  NOT NULL,
    grade              VARCHAR(200)  NOT NULL,
    unit               VARCHAR(10)   NOT NULL CHECK (unit IN ('KG', 'TONNE', 'LITRE', 'PIECE', 'BAG')),
    quantity_available NUMERIC(14,3) NOT NULL CHECK (quantity_available >= 0),
    price_minor        BIGINT        NOT NULL CHECK (price_minor > 0),
    currency           VARCHAR(3)    NOT NULL CHECK (currency IN ('INR', 'RUB')),
    status             VARCHAR(20)   NOT NULL CHECK (status IN ('ACTIVE', 'HIDDEN')),
    is_deleted         BOOLEAN       NOT NULL DEFAULT false,
    created_at         TIMESTAMPTZ   NOT NULL,
    updated_at         TIMESTAMPTZ   NOT NULL
);

CREATE INDEX products_company_id_idx ON products (company_id);

CREATE TABLE product_photos (
    id         UUID PRIMARY KEY,
    product_id UUID         NOT NULL REFERENCES products (id),
    file_key   VARCHAR(120) NOT NULL,
    position   INTEGER      NOT NULL,
    is_deleted BOOLEAN      NOT NULL DEFAULT false,
    created_at TIMESTAMPTZ  NOT NULL,
    updated_at TIMESTAMPTZ  NOT NULL
);

CREATE INDEX product_photos_product_id_idx ON product_photos (product_id);
