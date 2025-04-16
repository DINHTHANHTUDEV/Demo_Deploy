-- V7__Create_addresses_table.sql - PostgreSQL Compatible

CREATE TABLE addresses (
                           id BIGSERIAL PRIMARY KEY,                       -- Sử dụng BIGSERIAL cho BIGINT tự động tăng
                           user_id INT NOT NULL,
                           recipient_name VARCHAR(150) NOT NULL,           -- VARCHAR thay NVARCHAR
                           recipient_phone VARCHAR(20) NOT NULL,           -- Giữ nguyên VARCHAR
                           street_address VARCHAR(500) NOT NULL,           -- VARCHAR thay NVARCHAR
                           ward VARCHAR(100) NULL,                         -- VARCHAR thay NVARCHAR
                           district VARCHAR(100) NOT NULL,                 -- VARCHAR thay NVARCHAR
                           city VARCHAR(100) NOT NULL,                     -- VARCHAR thay NVARCHAR
                           country VARCHAR(10) NOT NULL DEFAULT 'VN',      -- VARCHAR thay NVARCHAR, thêm default
                           is_default_shipping BOOLEAN NOT NULL DEFAULT FALSE, -- BOOLEAN thay BIT, DEFAULT FALSE thay 0
                           is_default_billing BOOLEAN NOT NULL DEFAULT FALSE,  -- BOOLEAN thay BIT, DEFAULT FALSE thay 0
                           created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, -- TIMESTAMP thay DATETIME2, default CURRENT_TIMESTAMP
                           updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, -- TIMESTAMP thay DATETIME2, default CURRENT_TIMESTAMP

    -- Foreign Key constraint
                           CONSTRAINT fk_addresses_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE -- Xóa địa chỉ nếu user bị xóa
);

-- Tạo index bổ sung (đã loại bỏ NONCLUSTERED)
CREATE INDEX ix_addresses_userid ON addresses(user_id);

-- Lệnh GO đã được loại bỏ.
-- Đã bỏ tiền tố dbo.
-- Đã bỏ CLUSTERED/NONCLUSTERED.
-- Đã bỏ tên ràng buộc DEFAULT (DF_...)
-- Đã tích hợp PRIMARY KEY và FOREIGN KEY vào định nghĩa bảng.