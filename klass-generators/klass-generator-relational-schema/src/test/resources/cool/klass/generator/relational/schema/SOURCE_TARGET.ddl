drop table if exists SOURCE_TARGET;

create table SOURCE_TARGET
(
    source_key varchar(255) not null,
    target_parent_key varchar(255) not null,
    target_name varchar(255) not null
);
