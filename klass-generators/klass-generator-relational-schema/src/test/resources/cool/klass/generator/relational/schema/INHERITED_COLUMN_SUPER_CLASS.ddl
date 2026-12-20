drop table if exists INHERITED_COLUMN_SUPER_CLASS;

create table INHERITED_COLUMN_SUPER_CLASS
(
    key varchar(255) not null,
    inherited_value varchar(255) not null
);
