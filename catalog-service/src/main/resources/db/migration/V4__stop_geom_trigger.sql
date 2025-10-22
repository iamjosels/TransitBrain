create or replace function set_stop_geom()
returns trigger as $$
begin
  new.geom := ST_SetSRID(ST_MakePoint(new.lon, new.lat), 4326);
return new;
end;
$$ language plpgsql;

drop trigger if exists trg_stop_set_geom_ins on stop;
create trigger trg_stop_set_geom_ins
    before insert on stop
    for each row execute function set_stop_geom();

drop trigger if exists trg_stop_set_geom_upd on stop;
create trigger trg_stop_set_geom_upd
    before update of lat, lon on stop
    for each row execute function set_stop_geom();
