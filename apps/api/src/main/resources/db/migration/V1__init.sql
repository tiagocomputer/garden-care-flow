-- Schema inicial do Garden Care Flow

create table users (
    id                uuid primary key,
    name              varchar(255) not null,
    email             varchar(255) not null,
    password_hash     varchar(255) not null,
    timezone          varchar(64)  not null default 'America/Sao_Paulo',
    locale            varchar(16)  not null default 'pt-BR',
    email_verified_at timestamptz,
    created_at        timestamptz,
    updated_at        timestamptz,
    constraint uq_users_email unique (email)
);

create table gardens (
    id         uuid primary key,
    user_id    uuid         not null references users (id) on delete cascade,
    name       varchar(255) not null,
    location   varchar(255),
    type       varchar(32)  not null,
    created_at timestamptz,
    updated_at timestamptz
);
create index idx_gardens_user on gardens (user_id);

create table plant_species (
    id                      uuid primary key,
    common_name             varchar(255) not null,
    scientific_name         varchar(255),
    ideal_soil_type         varchar(255),
    ph_min                  double precision,
    ph_max                  double precision,
    planting_depth_cm       double precision,
    spacing_cm              double precision,
    waterings_per_week      integer      not null,
    avg_germination_days    integer      not null,
    avg_harvest_days        integer      not null,
    needs_transplant        boolean      not null default false,
    transplant_offset_days  integer,
    transplant_instructions text,
    pest_tips               text,
    fertilizing_tips        text,
    soil_preparation_steps  text,
    created_at              timestamptz,
    updated_at              timestamptz
);

create table plant_instances (
    id                       uuid primary key,
    user_id                  uuid         not null references users (id) on delete cascade,
    garden_id                uuid         not null references gardens (id) on delete cascade,
    species_id               uuid         not null references plant_species (id),
    nickname                 varchar(255) not null,
    planting_date            date         not null,
    origin                   varchar(16)  not null,
    expected_germination_date date,
    expected_harvest_date    date,
    expected_transplant_date date,
    needs_transplant         boolean      not null default false,
    status                   varchar(32)  not null,
    created_at               timestamptz,
    updated_at               timestamptz
);
create index idx_plant_instances_user on plant_instances (user_id);
create index idx_plant_instances_garden on plant_instances (garden_id);

create table watering_schedules (
    id                uuid primary key,
    plant_instance_id uuid    not null references plant_instances (id) on delete cascade,
    frequency_days    integer not null,
    preferred_time    time    not null,
    active            boolean not null default true,
    created_at        timestamptz,
    updated_at        timestamptz,
    constraint uq_watering_schedule_plant unique (plant_instance_id)
);

create table watering_logs (
    id                uuid primary key,
    user_id           uuid        not null references users (id) on delete cascade,
    plant_instance_id uuid        not null references plant_instances (id) on delete cascade,
    watered_at        timestamptz not null,
    amount_ml         integer,
    notes             text,
    client_id         uuid,
    created_at        timestamptz,
    updated_at        timestamptz,
    constraint uq_watering_user_client unique (user_id, client_id)
);
create index idx_watering_logs_plant on watering_logs (plant_instance_id);

create table reminders (
    id                uuid primary key,
    user_id           uuid        not null references users (id) on delete cascade,
    plant_instance_id uuid        references plant_instances (id) on delete cascade,
    type              varchar(32) not null,
    trigger_at        timestamptz not null,
    recurring         boolean     not null default false,
    recurrence_rule   varchar(64),
    status            varchar(16) not null,
    created_at        timestamptz,
    updated_at        timestamptz
);
create index idx_reminders_user on reminders (user_id);
create index idx_reminders_dispatch on reminders (status, trigger_at);
create index idx_reminders_plant_type_status on reminders (plant_instance_id, type, status);

create table device_tokens (
    id           uuid primary key,
    user_id      uuid         not null references users (id) on delete cascade,
    token        varchar(512) not null,
    platform     varchar(16)  not null,
    last_seen_at timestamptz  not null,
    created_at   timestamptz,
    updated_at   timestamptz,
    constraint uq_device_token unique (token)
);
create index idx_device_tokens_user on device_tokens (user_id);

create table notes (
    id                uuid primary key,
    user_id           uuid         not null references users (id) on delete cascade,
    plant_instance_id uuid         not null references plant_instances (id) on delete cascade,
    title             varchar(255) not null,
    content           text,
    created_at        timestamptz,
    updated_at        timestamptz
);
create index idx_notes_plant on notes (plant_instance_id);

create table pest_issues (
    id                uuid primary key,
    user_id           uuid        not null references users (id) on delete cascade,
    plant_instance_id uuid        not null references plant_instances (id) on delete cascade,
    occurred_at       timestamptz not null,
    description       text        not null,
    pest_type         varchar(255),
    action_taken      text,
    created_at        timestamptz,
    updated_at        timestamptz
);
create index idx_pest_issues_plant on pest_issues (plant_instance_id);
