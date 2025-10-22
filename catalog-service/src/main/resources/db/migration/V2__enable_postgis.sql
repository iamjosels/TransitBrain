create extension if not exists postgis;

alter table stop add column if not exists geom geometry(Point, 4326);
update stop
set geom = ST_SetSRID(ST_MakePoint(lon, lat), 4326)
where geom is null;

create index if not exists idx_stop_geom_gist on stop using gist (geom);

analyze stop;
