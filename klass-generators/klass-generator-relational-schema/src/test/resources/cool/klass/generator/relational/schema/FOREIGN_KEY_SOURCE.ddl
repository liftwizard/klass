drop table if exists FOREIGN_KEY_SOURCE;

create table FOREIGN_KEY_SOURCE
(
    key varchar(255) not null,
    first_target_key varchar(255) not null,
    second_target_key varchar(255) not null
);
