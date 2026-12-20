drop table if exists INHERITED_COLUMN_REDECLARING_SUB_CLASS;

create table INHERITED_COLUMN_REDECLARING_SUB_CLASS
(
    key varchar(255) not null,
    inherited_value varchar(255) not null
);
