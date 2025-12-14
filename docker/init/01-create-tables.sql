create table IF NOT EXISTS api_metrics_raw
(
    id          bigint auto_increment
    primary key,
    path        varchar(255) not null comment 'API path',
    method      varchar(10)  not null comment 'HTTP method',
    timestamp   bigint       not null comment 'request timestamp (ms)',
    status_code int          not null comment 'HTTP status code',
    duration    bigint       not null comment 'request duration (ms)'
    );

create index idx_path_method
    on api_metrics_raw (path, method);

create index idx_timestamp
    on api_metrics_raw (timestamp);
