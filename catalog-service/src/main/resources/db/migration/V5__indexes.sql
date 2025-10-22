create extension if not exists unaccent;
create extension if not exists pg_trgm;

create or replace function immutable_unaccent(text)
returns text
language sql
immutable
parallel safe
as $$ select unaccent($1) $$;

drop index if exists idx_stop_name_tsv;
create index idx_stop_name_tsv on stop
    using gin (to_tsvector('simple', immutable_unaccent(name)));

drop index if exists idx_stop_name_trgm;
create index idx_stop_name_trgm on stop
    using gin (immutable_unaccent(name) gin_trgm_ops);
