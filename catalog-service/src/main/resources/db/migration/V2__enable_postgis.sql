-- Activar PostGIS (necesitarás imagen postgres con extensión postgis o instalarla)
create extension if not exists postgis;

-- Agrega columna geometría y cárgala desde lat/lon
alter table stop add column if not exists geom geometry(Point, 4326);
update stop set geom = ST_SetSRID(ST_MakePoint(lon, lat), 4326) where geom is null;

-- Índice espacial GiST
create index if not exists idx_stop_geom_gist on stop using gist (geom);
