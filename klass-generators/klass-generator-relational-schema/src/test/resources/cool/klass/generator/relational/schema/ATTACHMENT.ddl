drop table if exists ATTACHMENT;

create table ATTACHMENT
(
    name varchar(255) not null,
    screenshot_digest varchar(64) not null
);
