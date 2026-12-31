drop table if exists MAPPED_SOURCE_HAS_TARGETS;

create table MAPPED_SOURCE_HAS_TARGETS
(
    source_id bigint not null,
    target_target_code varchar(64) not null
);
