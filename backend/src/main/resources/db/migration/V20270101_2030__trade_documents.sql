create table trade_documents (
    id uuid primary key,
    order_id uuid not null,
    document_type_id uuid not null,
    file_name varchar(255),
    file_key varchar(120),
    status varchar(20) not null check (status in ('MISSING','UPLOADED','ACCEPTED','REJECTED')),
    reason text,
    issued_on date,
    expires_on date,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    is_deleted boolean not null default false,
    unique (order_id, document_type_id)
);
