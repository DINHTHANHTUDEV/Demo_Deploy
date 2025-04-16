-- V18__Add_target_tiers_to_promotions.sql - PostgreSQL Compatible

-- DO $$ BEGIN RAISE NOTICE 'Adding target_tiers column to Promotions table...'; END; $$;

ALTER TABLE promotions
    ADD COLUMN target_tiers VARCHAR(100) NULL; -- Cho phép NULL nếu áp dụng cho mọi bậc

-- DO $$ BEGIN RAISE NOTICE 'Column target_tiers added successfully.'; END; $$;

-- Lệnh GO đã được loại bỏ.
-- Đã bỏ tiền tố dbo.
-- Đã sử dụng ADD COLUMN tường minh.