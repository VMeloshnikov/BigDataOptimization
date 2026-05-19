-- Добавляем последовательность, если её нет
CREATE SEQUENCE IF NOT EXISTS orders_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

-- Привязываем к таблице (если колонка id ещё не имеет default)
ALTER TABLE orders
    ALTER COLUMN id SET DEFAULT nextval('orders_seq');

-- Опционально: сделать последовательность зависимой от таблицы
ALTER SEQUENCE orders_seq OWNED BY orders.id;