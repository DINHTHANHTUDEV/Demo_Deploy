-- V11__Add_payment_method_to_orders.sql - PostgreSQL Compatible

-- Thêm cột lưu phương thức thanh toán
ALTER TABLE orders
    ADD COLUMN payment_method VARCHAR(50) NULL; -- Nên là NOT NULL nếu bắt buộc

-- Ghi chú: Cập nhật CHECK constraint cho status nếu cần thêm các trạng thái thanh toán
-- Ví dụ: Bỏ constraint cũ và thêm lại constraint mới bằng cú pháp PostgreSQL
-- ALTER TABLE orders DROP CONSTRAINT ck_orders_status; -- Thay bằng tên constraint thực tế (kiểm tra V1 nếu có)
-- ALTER TABLE orders ADD CONSTRAINT ck_orders_status CHECK (status IN ('PENDING', 'PROCESSING', 'SHIPPING', 'COMPLETED', 'CANCELLED', 'PAYMENT_PENDING', 'PAID', 'DELIVERED')); -- Thêm các trạng thái mới

-- Lệnh GO đã được loại bỏ.
-- Đã bỏ tiền tố dbo.
-- Các comment về CHECK constraint đã được giữ lại và ghi chú cú pháp PostgreSQL.