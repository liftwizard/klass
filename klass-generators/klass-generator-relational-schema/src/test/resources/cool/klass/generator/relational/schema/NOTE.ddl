drop table if exists NOTE;

create table NOTE
(
    name varchar(255) not null,
    body_digest varchar(64) not null,
    title varchar(255) not null
);
