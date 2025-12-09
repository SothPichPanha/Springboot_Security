alter table products
    add column user_id bigint null,add constraint fk_product_user foreign key (user_id) references users(id) on delete set null;