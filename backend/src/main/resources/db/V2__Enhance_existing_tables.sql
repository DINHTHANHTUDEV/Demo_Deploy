-- V2__Enhance_existing_tables.sql - PostgreSQL Compatible

-- --- Bảng Products ---
-- Thêm cột is_active để quản lý hiển thị sản phẩm
ALTER TABLE products
    ADD COLUMN is_active BOOLEAN NOT NULL DEFAULT TRUE; -- Sử dụng BOOLEAN và DEFAULT TRUE

-- Ghi chú: Các lệnh ALTER COLUMN cho created_at, updated_at, description dưới đây
-- có thể không cần thiết nếu V1__Initial_Schema.sql (phiên bản PostgreSQL)
-- đã định nghĩa chúng là TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP và TEXT.
-- Bỏ comment nếu bạn chắc chắn cần thay đổi chúng.
-- ALTER TABLE products ALTER COLUMN created_at SET DATA TYPE TIMESTAMP;
-- ALTER TABLE products ALTER COLUMN created_at SET NOT NULL;
-- ALTER TABLE products ALTER COLUMN created_at SET DEFAULT CURRENT_TIMESTAMP; -- Đảm bảo có default
-- ALTER TABLE products ALTER COLUMN updated_at SET DATA TYPE TIMESTAMP;
-- ALTER TABLE products ALTER COLUMN updated_at SET NOT NULL;
-- ALTER TABLE products ALTER COLUMN updated_at SET DEFAULT CURRENT_TIMESTAMP; -- Đảm bảo có default
-- ALTER TABLE products ALTER COLUMN description SET DATA TYPE TEXT;
-- ALTER TABLE products ALTER COLUMN description DROP NOT NULL; -- Chỉ chạy nếu trước đó nó là NOT NULL


-- --- Bảng Categories ---
-- Ghi chú: Các lệnh ALTER COLUMN cho created_at, updated_at, description dưới đây
-- có thể không cần thiết nếu V1__Initial_Schema.sql (phiên bản PostgreSQL)
-- đã định nghĩa chúng là TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP và TEXT.
-- Bỏ comment nếu bạn chắc chắn cần thay đổi chúng.
-- ALTER TABLE categories ALTER COLUMN created_at SET DATA TYPE TIMESTAMP;
-- ALTER TABLE categories ALTER COLUMN created_at SET NOT NULL;
-- ALTER TABLE categories ALTER COLUMN created_at SET DEFAULT CURRENT_TIMESTAMP; -- Đảm bảo có default
-- ALTER TABLE categories ALTER COLUMN updated_at SET DATA TYPE TIMESTAMP;
-- ALTER TABLE categories ALTER COLUMN updated_at SET NOT NULL;
-- ALTER TABLE categories ALTER COLUMN updated_at SET DEFAULT CURRENT_TIMESTAMP; -- Đảm bảo có default
-- ALTER TABLE categories ALTER COLUMN description SET DATA TYPE TEXT;
-- ALTER TABLE categories ALTER COLUMN description DROP NOT NULL; -- Chỉ chạy nếu trước đó nó là NOT NULL


-- --- Bảng Orders ---
-- Thêm cột để lưu thông tin khuyến mãi
ALTER TABLE orders
    ADD COLUMN promotion_id INT NULL, -- Cho phép NULL nếu không áp dụng KM
    ADD COLUMN discount_amount DECIMAL(18, 2) NOT NULL DEFAULT 0; -- Số tiền giảm giá thực tế

-- Ghi chú: Lệnh ALTER COLUMN cho order_date dưới đây
-- có thể không cần thiết nếu V1__Initial_Schema.sql (phiên bản PostgreSQL)
-- đã định nghĩa nó là TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP.
-- Bỏ comment nếu bạn chắc chắn cần thay đổi nó.
-- ALTER TABLE orders ALTER COLUMN order_date SET DATA TYPE TIMESTAMP;
-- ALTER TABLE orders ALTER COLUMN order_date SET NOT NULL;
-- ALTER TABLE orders ALTER COLUMN order_date SET DEFAULT CURRENT_TIMESTAMP; -- Đảm bảo có default


-- --- Bảng Users ---
-- Ghi chú: Lệnh ALTER COLUMN cho created_at dưới đây
-- có thể không cần thiết nếu V1__Initial_Schema.sql (phiên bản PostgreSQL)
-- đã định nghĩa nó là TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP.
-- Bỏ comment nếu bạn chắc chắn cần thay đổi nó.
-- ALTER TABLE users ALTER COLUMN created_at SET DATA TYPE TIMESTAMP;
-- ALTER TABLE users ALTER COLUMN created_at SET NOT NULL;
-- ALTER TABLE users ALTER COLUMN created_at SET DEFAULT CURRENT_TIMESTAMP; -- Đảm bảo có default


-- Ghi chú: Lệnh DROP TABLE order_items đã được comment lại vì V1 tạo ra bảng này.
-- Nếu bạn thực sự muốn xóa nó trong V2, hãy bỏ comment dòng dưới.
-- DROP TABLE IF EXISTS order_items;

-- Lệnh GO đã được loại bỏ hoàn toàn.