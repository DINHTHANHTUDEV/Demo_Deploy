-- V13__Create_cart_tables.sql - PostgreSQL Compatible

-- Bảng Carts: Lưu trữ thông tin giỏ hàng chính
CREATE TABLE carts (
                       id BIGSERIAL PRIMARY KEY,                       -- Sử dụng BIGSERIAL cho BIGINT tự động tăng
                       user_id INT NULL,                               -- FK đến Users, NULL cho guest
                       session_id VARCHAR(255) NULL,                   -- Lưu session ID cho guest cart
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, -- TIMESTAMP thay DATETIME2, default CURRENT_TIMESTAMP
                       updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, -- TIMESTAMP thay DATETIME2, default CURRENT_TIMESTAMP

    -- Foreign Key constraint (nếu user_id không null)
    -- Lưu ý: Đảm bảo bảng 'users' đã tồn tại
                       CONSTRAINT fk_carts_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE -- Xóa cart nếu user bị xóa

    -- Có thể thêm UNIQUE constraint cho user_id nếu mỗi user chỉ có 1 cart cố định
    -- CONSTRAINT uk_carts_user_id UNIQUE (user_id)
    -- Hoặc UNIQUE cho session_id nếu muốn đảm bảo session chỉ có 1 cart
    -- CONSTRAINT uk_carts_session_id UNIQUE (session_id)
);

-- Index để tìm cart nhanh chóng (đã loại bỏ NONCLUSTERED)
-- PostgreSQL hỗ trợ partial index với mệnh đề WHERE
CREATE INDEX ix_carts_userid ON carts(user_id) WHERE user_id IS NOT NULL;
CREATE INDEX ix_carts_sessionid ON carts(session_id) WHERE session_id IS NOT NULL;


-- Bảng CartItems: Lưu trữ các sản phẩm trong giỏ hàng
CREATE TABLE cart_items (
                            id BIGSERIAL PRIMARY KEY,                       -- Sử dụng BIGSERIAL
                            cart_id BIGINT NOT NULL,                        -- FK đến Carts
                            product_id INT NOT NULL,                        -- FK đến Products
                            quantity INT NOT NULL,
    -- Không lưu giá ở đây, luôn lấy giá mới nhất từ Products
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, -- TIMESTAMP thay DATETIME2, default CURRENT_TIMESTAMP
                            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, -- TIMESTAMP thay DATETIME2, default CURRENT_TIMESTAMP

    -- Foreign Key constraints
    -- Lưu ý: Đảm bảo bảng 'carts' và 'products' đã tồn tại
                            CONSTRAINT fk_cartitems_cart FOREIGN KEY (cart_id) REFERENCES carts(id) ON DELETE CASCADE, -- Xóa item nếu cart bị xóa
                            CONSTRAINT fk_cartitems_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE, -- Xóa item nếu product bị xóa

    -- Unique constraint cho mỗi sản phẩm trong giỏ hàng
                            CONSTRAINT uk_cartitems_cart_product UNIQUE (cart_id, product_id),

    -- Check constraint cho số lượng
                            CONSTRAINT ck_cartitems_quantity CHECK (quantity > 0)
);

-- Index để tìm item nhanh chóng (đã loại bỏ NONCLUSTERED)
CREATE INDEX ix_cartitems_cartid ON cart_items(cart_id);
CREATE INDEX ix_cartitems_productid ON cart_items(product_id);

-- Lệnh GO đã được loại bỏ.
-- Đã bỏ tiền tố dbo.
-- Đã bỏ CLUSTERED/NONCLUSTERED.
-- Đã bỏ tên ràng buộc DEFAULT (DF_...)
-- Đã tích hợp PRIMARY KEY, UNIQUE, FOREIGN KEY, CHECK vào định nghĩa bảng.
-- Đã đổi tên constraint và index thành lowercase_with_underscores.