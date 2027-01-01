drop table if exists RENAMED_TARGET;

create table RENAMED_TARGET
(
    target_code varchar(64) not null,
    name varchar(255)
);
