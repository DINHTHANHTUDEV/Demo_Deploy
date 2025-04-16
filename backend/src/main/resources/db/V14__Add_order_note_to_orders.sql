-- Thêm cột order_note vào bảng orders

ALTER TABLE orders
    ADD COLUMN order_note VARCHAR(500) NULL; -- VARCHAR thay NVARCHAR, NULL là mặc định

-- Lệnh GO đã được loại bỏ.
-- Đã bỏ tiền tố dbo.
-- Đã sử dụng ADD COLUMN tường minh.