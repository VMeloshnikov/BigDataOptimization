-- 🔹 1. Явное создание последовательности (имя должно совпадать с @SequenceGenerator)
CREATE SEQUENCE IF NOT EXISTS orders_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

-- 🔹 2. Мастер-таблица с партицированием
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT NOT NULL DEFAULT nextval('orders_seq'),
    user_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    status VARCHAR(20) DEFAULT 'CREATED',
    PRIMARY KEY (id, created_at) -- Partition key обязателен в составе PK
    ) PARTITION BY RANGE (created_at);

-- 🔹 3. Привязка последовательности к таблице (чтобы DROP TABLE удалял и seq)
ALTER SEQUENCE orders_seq OWNED BY orders.id;

-- 🔹 4. Партиции на 2 года вперёд
CREATE TABLE orders_2024 PARTITION OF orders
    FOR VALUES FROM ('2024-01-01') TO ('2025-01-01');
CREATE TABLE orders_2025 PARTITION OF orders
    FOR VALUES FROM ('2025-01-01') TO ('2026-01-01');
CREATE TABLE orders_2026 PARTITION OF orders
    FOR VALUES FROM ('2026-01-01') TO ('2027-01-01');

-- 🔹 5. Индексы (наследуются партициями)
CREATE INDEX idx_orders_user_created ON orders (user_id, created_at);
CREATE INDEX idx_orders_status ON orders (status);