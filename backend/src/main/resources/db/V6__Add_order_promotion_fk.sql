-- V6__Add_order_promotion_fk.sql - PostgreSQL Compatible

ALTER TABLE orders
    ADD CONSTRAINT fk_orders_promotion FOREIGN KEY (promotion_id)
        REFERENCES promotions (id)
        ON DELETE SET NULL; -- Nếu KM bị xóa, đặt promotion_id thành NULL trong Order

-- Lệnh GO đã được loại bỏ.
-- Đã bỏ tiền tố dbo.
-- Đã bỏ WITH CHECK và lệnh CHECK CONSTRAINT riêng biệt (không cần thiết trong PostgreSQL).
-- Đã đổi tên constraint thành lowercase_with_underscores cho nhất quán.