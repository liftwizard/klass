drop table if exists MAPPED_SOURCE;

create table MAPPED_SOURCE
(
    id bigint not null,
    main_target_target_code varchar(64),
    external_target_id bigint not null
);
