-- V10__Add_shipping_info_to_orders.sql - PostgreSQL Compatible

-- Thêm cột lưu ID phương thức vận chuyển
ALTER TABLE orders
    ADD COLUMN shipping_method_id INT NULL; -- Nên là NOT NULL nếu bắt buộc

-- Thêm cột lưu phí vận chuyển với giá trị mặc định
ALTER TABLE orders
    ADD COLUMN shipping_cost DECIMAL(18, 2) NOT NULL DEFAULT 0;

-- Thêm FK đến bảng ShippingMethods
-- Lưu ý: Đảm bảo bảng 'shipping_methods' đã tồn tại từ migration trước (V9)
ALTER TABLE orders
    ADD CONSTRAINT fk_orders_shipping_method FOREIGN KEY (shipping_method_id)
        REFERENCES shipping_methods (id)
        ON DELETE SET NULL; -- Nếu xóa phương thức VC, đặt shipping_method_id thành NULL

-- Lệnh GO đã được loại bỏ.
-- Đã bỏ tiền tố dbo.
-- Đã bỏ WITH CHECK và lệnh CHECK CONSTRAINT riêng biệt.
-- Đã bỏ tên ràng buộc DEFAULT (DF_...) và tích hợp vào ADD COLUMN.
-- Đã đổi tên constraint thành lowercase_with_underscores.
-- Đã tách các lệnh ADD COLUMN.