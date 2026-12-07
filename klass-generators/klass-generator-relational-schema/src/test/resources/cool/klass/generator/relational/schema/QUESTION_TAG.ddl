drop table if exists QUESTION_TAG;

create table QUESTION_TAG
(
    question_id bigint not null,
    tag_name varchar(255) not null,
    system_from timestamp not null,
    system_to timestamp not null
);
