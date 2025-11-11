-- Создание таблицы категорий
CREATE TABLE categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);

-- Создание таблицы товаров
CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    description TEXT,
    category_id BIGINT REFERENCES categories(id) ON DELETE SET NULL
);

-- Создание таблицы характеристик
CREATE TABLE attributes (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE
);

-- Создание связующей таблицы товаров и характеристик
CREATE TABLE product_attributes (
    product_id BIGINT REFERENCES products(id) ON DELETE CASCADE,
    attribute_id BIGINT REFERENCES attributes(id) ON DELETE CASCADE,
    value VARCHAR(255) NOT NULL,
    PRIMARY KEY (product_id, attribute_id)
);