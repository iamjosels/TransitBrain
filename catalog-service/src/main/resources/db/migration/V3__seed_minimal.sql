insert into agency(agency_id, name) values
    ('LIMA-MET', 'ATU Lima Metropolitana')
    on conflict (agency_id) do nothing;

insert into route(route_id, agency_id, short_name, long_name) values
                                                                  ('R001', 'LIMA-MET', '001', 'Ruta 001'),
                                                                  ('R002', 'LIMA-MET', '002', 'Ruta 002')
    on conflict (route_id) do nothing;

-- 3 paraderos de ejemplo (Cercado de Lima aprox)
insert into stop(stop_id, name, lat, lon) values
                                              ('S001', 'Paradero Central',   -12.046374, -77.042793),
                                              ('S002', 'Paradero Norte',     -12.040000, -77.030000),
                                              ('S003', 'Paradero Sur',       -12.055000, -77.050000)
    on conflict (stop_id) do nothing;

-- Actualiza la geometría (por si la V2 ya creó geom)
update stop set geom = ST_SetSRID(ST_MakePoint(lon, lat), 4326) where geom is null;
analyze stop;
