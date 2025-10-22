-- Habilitar extensiones necesarias
create extension if not exists unaccent;
create extension if not exists pg_trgm;

-- Wrapper inmutable sobre unaccent() para poder usarlo en índices
create or replace function immutable_unaccent(text)
returns text
language sql
immutable
parallel safe
as $$ select unaccent($1) $$;

-- (re)crear índices de búsqueda

-- Índice GIN sobre tsvector para búsqueda full-text sin acentos
drop index if exists idx_stop_name_tsv;
create index idx_stop_name_tsv on stop
    using gin (to_tsvector('simple', immutable_unaccent(name)));

-- Índice GIN trigram para búsquedas por ILIKE/acercamiento (opcional pero útil)
drop index if exists idx_stop_name_trgm;
create index idx_stop_name_trgm on stop
    using gin (immutable_unaccent(name) gin_trgm_ops);
