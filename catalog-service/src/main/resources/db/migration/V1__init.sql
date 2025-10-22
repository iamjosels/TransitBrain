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

-- B-tree por ahora (funciona), pero ver V2 para índice espacial real
create index if not exists idx_stop_geo on stop(lat, lon);
