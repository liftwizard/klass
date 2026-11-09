drop table if exists THUMBNAIL;

create table THUMBNAIL
(
    image_digest varchar(64) not null,
    caption varchar(255) not null
);
