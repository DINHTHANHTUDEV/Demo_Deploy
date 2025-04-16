-- V4__Create_articles_table.sql - PostgreSQL Compatible

CREATE TABLE articles (
                          id BIGSERIAL PRIMARY KEY,                       -- Sử dụng BIGSERIAL cho BIGINT tự động tăng
                          user_id INT NOT NULL,
                          title VARCHAR(255) NOT NULL,                    -- VARCHAR thay NVARCHAR
                          slug VARCHAR(300) NOT NULL UNIQUE,              -- VARCHAR thay NVARCHAR, UNIQUE constraint inline
                          content TEXT NOT NULL,                          -- TEXT thay NVARCHAR(MAX)
                          excerpt VARCHAR(500) NULL,                      -- VARCHAR thay NVARCHAR
                          featured_image_url VARCHAR(512) NULL,           -- Giữ nguyên VARCHAR
                          is_published BOOLEAN NOT NULL DEFAULT FALSE,    -- BOOLEAN thay BIT, DEFAULT FALSE thay 0
                          published_at TIMESTAMP NULL,                    -- TIMESTAMP thay DATETIME2
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, -- TIMESTAMP thay DATETIME2, default CURRENT_TIMESTAMP
                          updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, -- TIMESTAMP thay DATETIME2, default CURRENT_TIMESTAMP

    -- Foreign Key constraint
                          CONSTRAINT fk_articles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Tạo index bổ sung (đã loại bỏ NONCLUSTERED)
CREATE INDEX ix_articles_userid ON articles(user_id);
CREATE INDEX ix_articles_ispublished ON articles(is_published);

-- Lệnh GO đã được loại bỏ.
-- Đã bỏ tiền tố dbo.
-- Đã bỏ CLUSTERED/NONCLUSTERED.
-- Đã bỏ tên ràng buộc DEFAULT (DF_...)
-- Đã tích hợp PRIMARY KEY và UNIQUE vào định nghĩa bảng.