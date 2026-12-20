drop table if exists QUESTION_VOTE;

create table QUESTION_VOTE
(
    question_id bigint not null,
    user_id varchar(255) not null,
    system_from timestamp not null,
    system_to timestamp not null,
    score bigint not null,
    rank int not null,
    confidence float4 not null,
    voted_on timestamp not null,
    effective_on date not null
);
