drop table if exists PHOTO_METADATA;

create table PHOTO_METADATA
(
    photo_id bigint not null,
    system_from timestamp not null,
    system_to timestamp not null,
    digest varchar(64) not null,
    width bigint not null
);
