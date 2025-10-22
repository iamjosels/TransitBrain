-- V1__init.sql
create table if not exists agency (
                                      agency_id varchar(64) primary key,
    name      varchar(255) not null
    );

create table if not exists route (
                                     route_id   varchar(64) primary key,
    agency_id  varchar(64) not null references agency(agency_id),
    short_name varchar(64),
    long_name  varchar(255)
    );

create table if not exists stop (
                                    stop_id varchar(64) primary key,
    name    varchar(255) not null,
    lat     double precision not null,
    lon     double precision not null
    );

create index if not exists idx_route_agency on route(agency_id);
create index if not exists idx_stop_geo on stop(lat, lon);

-- SIN "IF NOT EXISTS" (Postgres no lo admite aquí)
alter table stop add constraint chk_stop_lat check (lat between -90 and 90);
alter table stop add constraint chk_stop_lon check (lon between -180 and 180);
