-- V8__Add_address_and_guest_info_to_orders.sql - PostgreSQL Compatible

-- Thêm cột user_id (cho phép NULL cho guest)
ALTER TABLE orders
    ADD COLUMN user_id INT NULL;

-- Thêm ràng buộc FK từ Orders.user_id đến Users.id (cho phép SET NULL nếu user bị xóa)
-- Lưu ý: Đảm bảo bảng 'users' đã tồn tại
ALTER TABLE orders
    ADD CONSTRAINT fk_orders_user FOREIGN KEY (user_id)
        REFERENCES users (id)
        ON DELETE SET NULL; -- Nếu user bị xóa, giữ lại đơn hàng nhưng user_id thành NULL

-- Thêm cột email cho guest
ALTER TABLE orders
    ADD COLUMN guest_email VARCHAR(255) NULL;

-- Thêm cột lưu ID địa chỉ đã chọn (cho user đăng nhập)
-- Lưu ý: Đảm bảo bảng 'addresses' đã tồn tại từ migration trước (ví dụ: V7)
ALTER TABLE orders
    ADD COLUMN shipping_address_id BIGINT NULL;
ALTER TABLE orders
    ADD COLUMN billing_address_id BIGINT NULL; -- Có thể chỉ cần shipping

-- Thêm ràng buộc FK (giả sử không xóa address, hoặc xử lý logic khi address bị xóa)
-- Lưu ý: Đảm bảo bảng 'addresses' đã tồn tại từ migration trước (ví dụ: V7)
ALTER TABLE orders
    ADD CONSTRAINT fk_orders_shippingaddress FOREIGN KEY(shipping_address_id)
        REFERENCES addresses (id)
        ON DELETE NO ACTION; -- Hoặc SET NULL nếu muốn

-- Tương tự cho billing_address_id nếu có và bảng addresses tồn tại
-- ALTER TABLE orders ADD CONSTRAINT fk_orders_billingaddress FOREIGN KEY(billing_address_id) REFERENCES addresses(id) ON DELETE NO ACTION;

-- Thêm các cột để copy/lưu địa chỉ cuối cùng của đơn hàng (quan trọng để giữ lịch sử đơn hàng)
ALTER TABLE orders
    ADD COLUMN shipping_recipient_name VARCHAR(150) NULL, -- VARCHAR thay NVARCHAR
    ADD COLUMN shipping_recipient_phone VARCHAR(20) NULL, -- Giữ nguyên VARCHAR
    ADD COLUMN shipping_street_address VARCHAR(500) NULL, -- VARCHAR thay NVARCHAR
    ADD COLUMN shipping_ward VARCHAR(100) NULL,           -- VARCHAR thay NVARCHAR
    ADD COLUMN shipping_district VARCHAR(100) NULL,       -- VARCHAR thay NVARCHAR
    ADD COLUMN shipping_city VARCHAR(100) NULL;           -- VARCHAR thay NVARCHAR

-- Cân nhắc làm cho các cột customer_* cũ nullable hoặc bỏ đi nếu không dùng nữa
-- Ví dụ (Đã sửa thành VARCHAR):
-- ALTER TABLE orders ALTER COLUMN customer_name SET DATA TYPE VARCHAR(150);
-- ALTER TABLE orders ALTER COLUMN customer_name DROP NOT NULL; -- Nếu trước đó là NOT NULL
-- ALTER TABLE orders ALTER COLUMN customer_phone SET DATA TYPE VARCHAR(20);
-- ALTER TABLE orders ALTER COLUMN customer_phone DROP NOT NULL; -- Nếu trước đó là NOT NULL
-- ALTER TABLE orders ALTER COLUMN customer_address SET DATA TYPE VARCHAR(500);
-- ALTER TABLE orders ALTER COLUMN customer_address DROP NOT NULL; -- Nếu trước đó là NOT NULL
-- Hoặc:
-- ALTER TABLE orders DROP COLUMN customer_name, DROP COLUMN customer_phone, DROP COLUMN customer_address;
-- LƯU Ý: DROP COLUMN là thay đổi phá vỡ, cần cập nhật Entity Java tương ứng!
-- Tạm thời nên giữ lại và cho phép NULL.

-- Lệnh GO đã được loại bỏ.
-- Đã bỏ tiền tố dbo.
-- Đã bỏ WITH CHECK và lệnh CHECK CONSTRAINT riêng biệt.
-- Đã đổi tên constraint thành lowercase_with_underscores.
-- Đã tách các lệnh ADD COLUMN thành các lệnh riêng biệt.