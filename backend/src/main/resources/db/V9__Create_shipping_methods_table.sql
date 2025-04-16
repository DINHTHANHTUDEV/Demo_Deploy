-- V9__Create_shipping_methods_table.sql - PostgreSQL Compatible

CREATE TABLE shipping_methods (
                                  id SERIAL PRIMARY KEY,                          -- Sử dụng SERIAL cho INT tự động tăng
                                  name VARCHAR(100) NOT NULL UNIQUE,              -- VARCHAR thay NVARCHAR, UNIQUE constraint inline
                                  description VARCHAR(255) NULL,                  -- VARCHAR thay NVARCHAR
                                  base_cost DECIMAL(18, 2) NOT NULL DEFAULT 0,    -- Giữ nguyên DECIMAL, thêm default
                                  estimated_days_min INT NULL,                    -- Giữ nguyên INT NULL
                                  estimated_days_max INT NULL,                    -- Giữ nguyên INT NULL
                                  is_active BOOLEAN NOT NULL DEFAULT TRUE        -- BOOLEAN thay BIT, DEFAULT TRUE thay 1
);

-- Thêm một vài phương thức mặc định nếu muốn (Đã bỏ tiền tố N' cho chuỗi)
INSERT INTO shipping_methods (name, description, base_cost, estimated_days_min, estimated_days_max, is_active) VALUES
                                                                                                                   ('Giao hàng tiêu chuẩn', 'Giao hàng dự kiến trong vòng 3-5 ngày làm việc', 30000, 3, 5, TRUE),
                                                                                                                   ('Giao hàng nhanh', 'Giao hàng trong ngày hoặc ngày làm việc tiếp theo (nội thành)', 50000, 1, 2, TRUE);

-- Lệnh GO đã được loại bỏ.
-- Đã bỏ tiền tố dbo.
-- Đã bỏ CLUSTERED/NONCLUSTERED.
-- Đã bỏ tên ràng buộc DEFAULT (DF_...)
-- Đã tích hợp PRIMARY KEY và UNIQUE vào định nghĩa bảng.
-- Đã bỏ tiền tố N' trong lệnh INSERT.