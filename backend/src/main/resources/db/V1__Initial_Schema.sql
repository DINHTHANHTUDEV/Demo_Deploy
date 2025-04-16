-- V1__Initial_Schema.sql - PostgreSQL Compatible

-- Bảng categories
CREATE TABLE categories
(
    id          SERIAL PRIMARY KEY,                     -- Sử dụng SERIAL cho cột ID tự động tăng (thay thế IDENTITY)
    name        VARCHAR(255)        NOT NULL UNIQUE,    -- VARCHAR thay nvarchar, UNIQUE constraint inline
    slug        VARCHAR(255)        NOT NULL UNIQUE,    -- VARCHAR thay nvarchar, UNIQUE constraint inline
    description TEXT,                                   -- TEXT thay nvarchar(max)
    created_at  TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP, -- TIMESTAMP thay datetime, thêm default
    updated_at  TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP  -- TIMESTAMP thay datetime, thêm default
);

-- Bảng orders
CREATE TABLE orders
(
    id               SERIAL PRIMARY KEY,              -- Sử dụng SERIAL
    customer_name    VARCHAR(150),                    -- VARCHAR
    customer_phone   VARCHAR(20),                     -- VARCHAR
    customer_address VARCHAR(500),                    -- VARCHAR
    total_amount     DECIMAL(18, 2)      NOT NULL,
    status           VARCHAR(50)         NOT NULL DEFAULT 'PENDING', -- VARCHAR thay nvarchar, thêm NOT NULL
    order_date       TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP -- TIMESTAMP thay datetime, thêm default
);

-- Bảng products
CREATE TABLE products
(
    id          SERIAL PRIMARY KEY,              -- Sử dụng SERIAL
    name        VARCHAR(255)        NOT NULL,
    slug        VARCHAR(255)        NOT NULL UNIQUE,    -- VARCHAR thay nvarchar, UNIQUE constraint inline
    description TEXT,                                   -- TEXT thay nvarchar(max)
    price       DECIMAL(18, 2)      NOT NULL,
    stock       INT                 NOT NULL DEFAULT 0, -- Thêm NOT NULL
    image_url   VARCHAR(512),                    -- VARCHAR thay nvarchar
    dimensions  VARCHAR(100),                    -- VARCHAR thay nvarchar
    material    VARCHAR(100),                    -- VARCHAR thay nvarchar
    category_id INT,
    created_at  TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP, -- TIMESTAMP thay datetime, thêm default
    updated_at  TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP, -- TIMESTAMP thay datetime, thêm default
    CONSTRAINT fk_products_on_category FOREIGN KEY (category_id) REFERENCES categories (id) -- Foreign key constraint inline
);

-- Bảng order_items
CREATE TABLE order_items
(
    id                SERIAL PRIMARY KEY,           -- Sử dụng SERIAL
    order_id          INT                 NOT NULL,
    product_id        INT,
    quantity          INT                 NOT NULL,
    price_at_purchase DECIMAL(18, 2)      NOT NULL,
    CONSTRAINT fk_orderitems_on_order FOREIGN KEY (order_id) REFERENCES orders (id),    -- Foreign key constraint inline
    CONSTRAINT fk_orderitems_on_product FOREIGN KEY (product_id) REFERENCES products (id) -- Foreign key constraint inline
);

-- Bảng users
CREATE TABLE users
(
    id         SERIAL PRIMARY KEY,           -- Sử dụng SERIAL
    username   VARCHAR(100)        NOT NULL UNIQUE, -- VARCHAR thay nvarchar, UNIQUE constraint inline
    password   VARCHAR(255)        NOT NULL,       -- VARCHAR thay nvarchar
    full_name  VARCHAR(150),                   -- VARCHAR thay nvarchar
    role       VARCHAR(50)         NOT NULL,       -- VARCHAR thay nvarchar
    created_at TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP -- TIMESTAMP thay datetime, thêm default
);

-- Các lệnh ALTER TABLE ADD CONSTRAINT UNIQUE và ADD CONSTRAINT FOREIGN KEY đã được tích hợp
-- vào các lệnh CREATE TABLE ở trên, nên không cần thiết ở đây nữa.
-- Lệnh GO đã được loại bỏ.