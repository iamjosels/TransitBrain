-- índice para filtrar rutas por agencia
create index if not exists idx_route_agency on route(agency_id);
