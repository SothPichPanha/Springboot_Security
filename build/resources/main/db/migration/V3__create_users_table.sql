create table users (
    id bigint primary key auto_increment,
    username varchar(50) not null unique,
    password varchar(100) not null,
    role varchar(20) not null default 'USER',
    created_at timestamp default current_timestamp,
    updated_at timestamp default current_timestamp on update current_timestamp
);  