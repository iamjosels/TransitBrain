-- Agrega campos comunes de GTFS a la tabla route (opcionales)
alter table route
    add column if not exists type integer,                 -- GTFS route_type
    add column if not exists color varchar(6),             -- hex RGB sin '#'
    add column if not exists text_color varchar(6);        -- hex RGB sin '#'

-- índice por agency_id ya agregado en V5, validamos
create index if not exists idx_route_agency on route(agency_id);
