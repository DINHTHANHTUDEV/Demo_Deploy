-- V5__Create_promotions_table.sql - PostgreSQL Compatible

CREATE TABLE promotions (
                            id SERIAL PRIMARY KEY,                          -- Sử dụng SERIAL cho INT tự động tăng
                            code VARCHAR(50) NOT NULL UNIQUE,               -- Giữ nguyên VARCHAR, UNIQUE constraint inline
                            name VARCHAR(255) NULL,                         -- VARCHAR thay NVARCHAR
                            description VARCHAR(500) NULL,                  -- VARCHAR thay NVARCHAR
                            discount_type VARCHAR(20) NOT NULL,             -- VARCHAR thay NVARCHAR
                            discount_value DECIMAL(18, 2) NOT NULL,
                            start_date TIMESTAMP NOT NULL,                  -- TIMESTAMP thay DATETIME2
                            end_date TIMESTAMP NOT NULL,                    -- TIMESTAMP thay DATETIME2
                            max_usage INT NULL,                             -- Giữ nguyên INT NULL
                            current_usage INT NOT NULL DEFAULT 0,           -- Giữ nguyên INT, thêm default
                            min_order_value DECIMAL(18, 2) NULL,            -- Giữ nguyên DECIMAL NULL
                            is_active BOOLEAN NOT NULL DEFAULT TRUE,       -- BOOLEAN thay BIT, DEFAULT TRUE thay 1
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, -- TIMESTAMP thay DATETIME2, default CURRENT_TIMESTAMP
                            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, -- TIMESTAMP thay DATETIME2, default CURRENT_TIMESTAMP

    -- Check constraints
                            CONSTRAINT ck_promotions_discounttype CHECK (discount_type IN ('PERCENTAGE', 'FIXED_AMOUNT')),
                            CONSTRAINT ck_promotions_discountvalue CHECK (discount_value >= 0),
                            CONSTRAINT ck_promotions_dates CHECK (end_date >= start_date),
                            CONSTRAINT ck_promotions_usage CHECK (current_usage >= 0)
);

-- Tạo index bổ sung (đã loại bỏ NONCLUSTERED)
CREATE INDEX ix_promotions_isactive_dates ON promotions(is_active, start_date, end_date);

-- Lệnh GO đã được loại bỏ.
-- Đã bỏ tiền tố dbo.
-- Đã bỏ CLUSTERED/NONCLUSTERED.
-- Đã bỏ tên ràng buộc DEFAULT (DF_...)
-- Đã tích hợp PRIMARY KEY và UNIQUE vào định nghĩa bảng.