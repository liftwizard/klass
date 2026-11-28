drop table if exists PHOTO;

create table PHOTO
(
    id bigint not null,
    system_from timestamp not null,
    system_to timestamp not null
);
