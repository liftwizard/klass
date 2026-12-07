drop table if exists TAG;

create table TAG
(
    name varchar(255) not null,
    system_from timestamp not null,
    system_to timestamp not null
);
