-- V3__Create_product_reviews_table.sql - PostgreSQL Compatible

CREATE TABLE product_reviews (
                                 id BIGSERIAL PRIMARY KEY,                       -- Sử dụng BIGSERIAL cho BIGINT tự động tăng
                                 product_id INT NOT NULL,
                                 user_id INT NOT NULL,
                                 rating SMALLINT NOT NULL,                       -- SMALLINT thay cho TINYINT (PostgreSQL không có TINYINT)
                                 comment TEXT NULL,                              -- TEXT thay NVARCHAR(MAX)
                                 is_approved BOOLEAN NOT NULL DEFAULT TRUE,      -- BOOLEAN thay BIT, DEFAULT TRUE thay 1
                                 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, -- TIMESTAMP thay DATETIME2, default CURRENT_TIMESTAMP
                                 updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, -- TIMESTAMP thay DATETIME2, default CURRENT_TIMESTAMP

    -- Foreign Key constraints
                                 CONSTRAINT fk_productreviews_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
                                 CONSTRAINT fk_productreviews_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,

    -- Check constraint
                                 CONSTRAINT ck_productreviews_rating CHECK (rating BETWEEN 1 AND 5)
);

-- PostgreSQL tự động tạo index cho khóa chính và khóa ngoại.
-- Tạo index bổ sung nếu cần thiết cho truy vấn cụ thể (đã giữ lại)
CREATE INDEX ix_productreviews_productid ON product_reviews(product_id);
CREATE INDEX ix_productreviews_userid ON product_reviews(user_id);

-- Lệnh GO đã được loại bỏ.
-- Đã bỏ tiền tố dbo.
-- Đã bỏ CLUSTERED và NONCLUSTERED (PostgreSQL có cách xử lý index khác).
-- Đã bỏ tên ràng buộc DEFAULT (DF_...)