-- V17__Add_customer_tier_and_spending.sql - PostgreSQL Compatible

-- DO $$ BEGIN RAISE NOTICE 'Adding customer tier and total spent columns to Users table...'; END; $$;

-- Thêm cột total_spent với giá trị mặc định
ALTER TABLE users
    ADD COLUMN total_spent DECIMAL(18, 2) NOT NULL DEFAULT 0; -- Tổng chi tiêu

-- Thêm cột tier với giá trị mặc định
ALTER TABLE users
    ADD COLUMN tier VARCHAR(20) NOT NULL DEFAULT 'BRONZE'; -- Bậc khách hàng (BRONZE, SILVER, GOLD, DIAMOND)

-- Thêm cột is_active với giá trị mặc định
ALTER TABLE users
    ADD COLUMN is_active BOOLEAN NOT NULL DEFAULT TRUE; -- Thêm cột trạng thái hoạt động cho user (BOOLEAN thay BIT)

-- Thêm CHECK constraint cho cột tier
ALTER TABLE users
    ADD CONSTRAINT ck_users_tier CHECK (tier IN ('BRONZE', 'SILVER', 'GOLD', 'DIAMOND'));

-- (Tùy chọn) Tạo index cho cột tier và is_active để lọc nhanh hơn (đã loại bỏ NONCLUSTERED)
CREATE INDEX ix_users_tier ON users(tier);
CREATE INDEX ix_users_isactive ON users(is_active);

-- DO $$ BEGIN RAISE NOTICE 'Columns added and constraints/indexes created successfully.'; END; $$;

-- Lệnh GO đã được loại bỏ.
-- Đã bỏ tiền tố dbo.
-- Đã bỏ tên ràng buộc DEFAULT (DF_...) và tích hợp vào ADD COLUMN.
-- Đã tách các lệnh ADD COLUMN.
-- Đã đổi BIT thành BOOLEAN và DEFAULT 1 thành DEFAULT TRUE.
-- Đã đổi tên constraint và index thành lowercase_with_underscores.
-- Đã bỏ CLUSTERED/NONCLUSTERED khỏi index.