drop table if exists MANAGERS_HAVE_REPORTS;

create table MANAGERS_HAVE_REPORTS
(
    manager_id bigint not null,
    report_id bigint not null
);
