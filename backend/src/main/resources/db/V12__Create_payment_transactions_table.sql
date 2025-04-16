-- V12__Create_payment_transactions_table.sql - PostgreSQL Compatible

CREATE TABLE payment_transactions (
                                      id BIGSERIAL PRIMARY KEY,                       -- Sử dụng BIGSERIAL cho BIGINT tự động tăng
                                      order_id INT NOT NULL,
                                      gateway_transaction_id VARCHAR(255) NULL,       -- Giữ nguyên VARCHAR
                                      payment_gateway VARCHAR(50) NOT NULL,           -- Giữ nguyên VARCHAR
                                      amount DECIMAL(18, 2) NOT NULL,                 -- Giữ nguyên DECIMAL
                                      status VARCHAR(50) NOT NULL,                    -- Giữ nguyên VARCHAR (PENDING, SUCCESS, FAILED, CANCELED,...)
                                      transaction_time TIMESTAMP NOT NULL,            -- TIMESTAMP thay DATETIME2
                                      raw_response TEXT NULL,                         -- TEXT thay NVARCHAR(MAX)
                                      created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, -- TIMESTAMP thay DATETIME2, default CURRENT_TIMESTAMP

    -- Foreign Key constraint
                                      CONSTRAINT fk_paymenttransactions_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE -- Xóa giao dịch nếu xóa đơn hàng
);

-- Tạo index bổ sung (đã loại bỏ NONCLUSTERED)
CREATE INDEX ix_paymenttransactions_orderid ON payment_transactions(order_id);
CREATE INDEX ix_paymenttransactions_gatewayid ON payment_transactions(gateway_transaction_id);

-- Lệnh GO đã được loại bỏ.
-- Đã bỏ tiền tố dbo.
-- Đã bỏ CLUSTERED/NONCLUSTERED.
-- Đã bỏ tên ràng buộc DEFAULT (DF_...)
-- Đã tích hợp PRIMARY KEY và FOREIGN KEY vào định nghĩa bảng.
-- Đã đổi tên constraint và index thành lowercase_with_underscores.