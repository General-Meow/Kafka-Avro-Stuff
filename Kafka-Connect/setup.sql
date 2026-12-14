CREATE DATABASE ecommerce;
-- change to the ecommerce db
\c ecommerce;

SELECT current_database();

CREATE TABLE orders (
                        id UUID PRIMARY KEY,
                        customer_id UUID NOT NULL,
                        product_name TEXT NOT NULL,
                        amount NUMERIC(10,2),
                        status TEXT NOT NULL,
                        created_at TIMESTAMP DEFAULT NOW()
);

-- check to see if the replication is set to F/Full, this will enable the kafka message to have both the before snapshot
-- and the after
-- if the value is 'c' which is a yugabyte specific value, you will only get the after value
SELECT
    n.nspname AS schema_name,
    c.relname AS table_name,
    c.relreplident AS replica_identity
FROM pg_class c
         JOIN pg_namespace n ON n.oid = c.relnamespace
WHERE n.nspname = 'public'
  AND c.relname = 'orders';

-- if you want full replication run
ALTER TABLE public.orders REPLICA IDENTITY FULL;

-- enable replication
SELECT *
FROM pg_create_logical_replication_slot(
        'ecommerce_orders_slot',
        'yb_grpc'
     );
-- create the stream
CREATE PUBLICATION ecommerce_orders_publication
    FOR TABLE public.orders;

-- if you want to start again or debug
SELECT slot_name, plugin, yb_stream_id FROM pg_replication_slots;
SELECT * FROM pg_publication;
SELECT version();
SELECT * FROM pg_publication_tables;

SELECT pg_drop_replication_slot('ecommerce_orders_slot');
--


-- insert and update data to get messages to appear
INSERT INTO orders (
    id,
    customer_id,
    product_name,
    amount,
    status
)
VALUES (
           gen_random_uuid(),
           gen_random_uuid(),
           'MacBook Pro',
           2499.99,
           'CREATED'
       );
UPDATE orders Set amount = 3000.00, status = 'DELIVERED' where id = 'a06cf157-8ecf-43ea-9bb0-61d30fe25062';

select * from orders;

