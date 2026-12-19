drop table if exists SHARED_FOREIGN_KEY_CHILD;

create table SHARED_FOREIGN_KEY_CHILD
(
    id bigint not null,
    parent_id bigint not null,
    score int not null
);
