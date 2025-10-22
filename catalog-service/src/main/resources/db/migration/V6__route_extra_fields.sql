alter table route
    add column if not exists type integer,
    add column if not exists color varchar(6),
    add column if not exists text_color varchar(6);
