-- Vxx__Add_Initial_Sample_Data.sql - PostgreSQL Compatible
-- Script tạo dữ liệu mẫu ban đầu cho các bảng

-- Sử dụng DO $$ BEGIN ... END; $$ để thông báo nếu cần, hoặc chỉ cần comment
-- DO $$ BEGIN RAISE NOTICE 'Starting data insertion...'; END; $$;

-- 1. Thêm Users
-- DO $$ BEGIN RAISE NOTICE 'Inserting sample users...'; END; $$;
INSERT INTO users (username, password, full_name, role, created_at) VALUES
                                                                        ('admin', '$2a$10$pUQX7MsCQK/YhNtv5QbKVeRAfF3JiLfeP.yYOnwogHKDTJQe4LfLu', 'Administrator', 'ADMIN', CURRENT_TIMESTAMP), -- Mật khẩu là 'password' đã hash
                                                                        ('customer1', '$2a$10$pUQX7MsCQK/YhNtv5QbKVeRAfF3JiLfeP.yYOnwogHKDTJQe4LfLu', 'Nguyễn Văn A', 'CUSTOMER', CURRENT_TIMESTAMP), -- Mật khẩu là 'password' đã hash
                                                                        ('customer2', '$2a$10$pUQX7MsCQK/YhNtv5QbKVeRAfF3JiLfeP.yYOnwogHKDTJQe4LfLu', 'Trần Thị B', 'CUSTOMER', CURRENT_TIMESTAMP); -- Mật khẩu là 'password' đã hash

-- 2. Thêm Categories
-- DO $$ BEGIN RAISE NOTICE 'Inserting sample categories...'; END; $$;
INSERT INTO categories (name, slug, description, created_at, updated_at) VALUES
                                                                             ('Tượng Di Lặc', 'tuong-di-lac', 'Tượng Phật Di Lặc mang ý nghĩa vui vẻ, hạnh phúc và tài lộc.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                                                                             ('Tượng Quan Công', 'tuong-quan-cong', 'Tượng Quan Công (Quan Vũ) tượng trưng cho sự trung thành, dũng cảm và bảo vệ.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                                                                             ('Tượng Phật Bà Quan Âm', 'tuong-phat-ba-quan-am', 'Tượng Phật Bà Quan Âm biểu tượng cho lòng từ bi, cứu khổ cứu nạn.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                                                                             ('Tỳ Hưu Phong Thủy', 'ty-huu-phong-thuy', 'Tỳ Hưu là linh vật chiêu tài, giữ lộc và hóa giải sát khí.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                                                                             ('Thiềm Thừ (Cóc Ngậm Tiền)', 'thiem-thu-coc-ngam-tien', 'Thiềm Thừ mang lại may mắn về tiền bạc, sự thịnh vượng.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Ghi chú: Giả định ID dựa trên thứ tự INSERT cho dữ liệu mẫu.
-- Category IDs: 1 (Di Lặc), 2 (Quan Công), 3 (Quan Âm), 4 (Tỳ Hưu), 5 (Thiềm Thừ)
-- User IDs: 1 (admin), 2 (customer1), 3 (customer2)
-- Nếu cần ID chính xác, sử dụng RETURNING id và các kỹ thuật khác.

-- 3. Thêm Products
-- DO $$ BEGIN RAISE NOTICE 'Inserting sample products...'; END; $$;
INSERT INTO products (name, slug, description, price, stock, image_url, dimensions, material, category_id, is_active, created_at, updated_at) VALUES
                                                                                                                                                  ('Tượng Di Lặc Cưỡi Cá Chép Gỗ Hương', 'tuong-di-lac-cuoi-ca-chep-go-huong', '<p>Tượng Phật Di Lặc ngồi trên cá chép bằng <strong>gỗ hương đỏ</strong> tự nhiên.</p><ul><li>Kích thước: Cao 40cm x Rộng 30cm x Sâu 20cm</li><li>Ý nghĩa: Mang lại may mắn, tài lộc và thành công trong sự nghiệp (cá chép vượt vũ môn).</li></ul>', 5500000, 8, 'https://phapduyen.com/wp-content/uploads/2018/03/T%C6%B0%E1%BB%A3ng-Ph%E1%BA%ADt-Di-L%E1%BA%B7c-Ng%E1%BB%93i-B%E1%BA%B1ng-%C4%90%E1%BB%93ng-Cao-38-%E2%80%93-50cm-800x800.jpg', '40x30x20 cm', 'Gỗ Hương Đỏ', 1, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP), -- cat_id = 1 (Di Lặc), is_active = TRUE
                                                                                                                                                  ('Tượng Di Lặc Vác Cành Đào Gỗ Mun', 'tuong-di-lac-vac-canh-dao-go-mun', '<p>Phật Di Lặc vui tươi vác cành đào tiên, chế tác từ <em>gỗ mun sừng</em> quý hiếm.</p><p>Biểu tượng cho sức khỏe, trường thọ và hạnh phúc viên mãn.</p>', 12800000, 3, 'https://phapduyen.com/wp-content/uploads/2018/03/T%C6%B0%E1%BB%A3ng-Ph%E1%BA%ADt-Di-L%E1%BA%B7c-Ng%E1%BB%93i-B%E1%BA%B1ng-%C4%90%E1%BB%93ng-Cao-38-%E2%80%93-50cm-800x800.jpg', 'Cao 60cm', 'Gỗ Mun Sừng', 1, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP), -- cat_id = 1 (Di Lặc), is_active = TRUE
                                                                                                                                                  ('Tượng Quan Công Cưỡi Ngựa Gỗ Trắc Đỏ Đen', 'tuong-quan-cong-cuoi-ngua-go-trac', 'Tượng Quan Công oai phong cưỡi ngựa Xích Thố, làm từ gỗ trắc đỏ đen liền khối.<br>Thể hiện khí phách anh hùng, trấn trạch, trừ tà.', 18000000, 2, 'https://phapduyen.com/wp-content/uploads/2018/03/T%C6%B0%E1%BB%A3ng-Ph%E1%BA%ADt-Di-L%E1%BA%B7c-Ng%E1%BB%93i-B%E1%BA%B1ng-%C4%90%E1%BB%93ng-Cao-38-%E2%80%93-50cm-800x800.jpg', 'Cao 70cm', 'Gỗ Trắc Đỏ Đen', 2, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP), -- cat_id = 2 (Quan Công), is_active = TRUE
                                                                                                                                                  ('Tượng Phật Bà Quan Âm Ngồi Đài Sen Gỗ Pơ Mu', 'tuong-phat-ba-quan-am-pomu', 'Tượng Quan Thế Âm Bồ Tát ngồi thiền trên đài sen, gỗ Pơ Mu thơm nhẹ.<br>Mang lại bình an, giải trừ phiền não.', 6200000, 10, 'https://phapduyen.com/wp-content/uploads/2018/03/T%C6%B0%E1%BB%A3ng-Ph%E1%BA%ADt-Di-L%E1%BA%B7c-Ng%E1%BB%93i-B%E1%BA%B1ng-%C4%90%E1%BB%93ng-Cao-38-%E2%80%93-50cm-800x800.jpg', 'Cao 50cm', 'Gỗ Pơ Mu', 3, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP), -- cat_id = 3 (Quan Âm), is_active = TRUE
                                                                                                                                                  ('Cặp Tỳ Hưu Xanh Ngọc Pakistan Lớn', 'cap-ty-huu-xanh-ngoc-pakistan-lon', 'Cặp Tỳ Hưu chế tác từ đá xanh ngọc Pakistan tự nhiên, vân đẹp.<br>Linh vật số 1 về chiêu tài, hút lộc, đặc biệt tốt cho kinh doanh.', 4500000, 15, 'https://phapduyen.com/wp-content/uploads/2018/03/T%C6%B0%E1%BB%A3ng-Ph%E1%BA%ADt-Di-L%E1%BA%B7c-Ng%E1%BB%93i-B%E1%BA%B1ng-%C4%90%E1%BB%93ng-Cao-38-%E2%80%93-50cm-800x800.jpg', 'Dài 20cm', 'Đá Ngọc Pakistan', 4, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP), -- cat_id = 4 (Tỳ Hưu), is_active = TRUE
                                                                                                                                                  ('Thiềm Thừ Gỗ Nu Nghiến Độc Đáo', 'thiem-thu-go-nu-nghien', 'Cóc 3 chân ngậm tiền vàng, chế tác từ gỗ nu nghiến với vân hoa độc đáo.<br>Đặt ở bàn thờ Thần Tài, quầy thu ngân để hút tài lộc.', 3900000, 7, 'https://phapduyen.com/wp-content/uploads/2018/03/T%C6%B0%E1%BB%A3ng-Ph%E1%BA%ADt-Di-L%E1%BA%B7c-Ng%E1%BB%93i-B%E1%BA%B1ng-%C4%90%E1%BB%93ng-Cao-38-%E2%80%93-50cm-800x800.jpg', 'Ngang 25cm', 'Gỗ Nu Nghiến', 5, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP), -- cat_id = 5 (Thiềm Thừ), is_active = TRUE
                                                                                                                                                  ('Tượng Di Lặc Gỗ Thông (Hết Hàng)', 'tuong-di-lac-go-thong-het-hang', 'Mẫu tượng Di Lặc giá rẻ bằng gỗ thông, đã ngừng kinh doanh.', 800000, 0, 'https://phapduyen.com/wp-content/uploads/2018/03/T%C6%B0%E1%BB%A3ng-Ph%E1%BA%ADt-Di-L%E1%BA%B7c-Ng%E1%BB%93i-B%E1%BA%B1ng-%C4%90%E1%BB%93ng-Cao-38-%E2%80%93-50cm-800x800.jpg', 'Cao 30cm', 'Gỗ Thông', 1, FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP); -- cat_id = 1 (Di Lặc), is_active = FALSE

-- 4. Thêm Promotions
-- DO $$ BEGIN RAISE NOTICE 'Inserting sample promotions...'; END; $$;
INSERT INTO promotions (code, name, description, discount_type, discount_value, start_date, end_date, max_usage, min_order_value, is_active, created_at, updated_at) VALUES
                                                                                                                                                                         ('GIAM10', 'Giảm giá 10% đơn hàng đầu tiên', 'Giảm 10% cho tổng giá trị đơn hàng đầu tiên trên 500.000đ', 'PERCENTAGE', 10.00, CURRENT_TIMESTAMP - INTERVAL '1 day', CURRENT_TIMESTAMP + INTERVAL '3 month', NULL, 500000.00, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP), -- KM đang hoạt động
                                                                                                                                                                         ('KM200K', 'Giảm 200k đơn hàng trên 2 triệu', 'Giảm trực tiếp 200.000đ cho đơn hàng từ 2.000.000đ', 'FIXED_AMOUNT', 200000.00, CURRENT_TIMESTAMP - INTERVAL '2 month', CURRENT_TIMESTAMP - INTERVAL '1 day', 100, 2000000.00, FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP), -- KM đã hết hạn
                                                                                                                                                                         ('NOEL2024', 'Khuyến mãi Giáng Sinh', 'Giảm 15% toàn bộ sản phẩm', 'PERCENTAGE', 15.00, '2024-12-15 00:00:00', '2024-12-25 23:59:59', NULL, NULL, FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP); -- KM chưa tới ngày hoặc đã qua

-- 5. Thêm Articles (bài viết)
-- DO $$ BEGIN RAISE NOTICE 'Inserting sample articles...'; END; $$;
INSERT INTO articles (user_id, title, slug, content, excerpt, is_published, published_at, created_at, updated_at) VALUES
                                                                                                                      (1, -- Giả định admin user_id = 1
                                                                                                                       'Cách Bài Trí Tượng Di Lặc Để Hút Tài Lộc Tối Đa',
                                                                                                                       'cach-bai-tri-tuong-di-lac-de-hut-tai-loc',
                                                                                                                       '<h2>Đặt Tượng Di Lặc Ở Đâu?</h2><p>Vị trí tốt nhất để đặt tượng Phật Di Lặc là ở cung Đông Nam của phòng khách, phòng làm việc hoặc toàn bộ ngôi nhà. Đây là cung tài lộc theo phong thủy.</p><h3>Lưu ý quan trọng:</h3><ul><li>Không đặt tượng trực tiếp xuống sàn nhà.</li><li>Đặt tượng ở nơi sạch sẽ, trang trọng.</li><li>Luôn giữ cho tượng sạch sẽ.</li></ul><p>Chúc bạn và gia đình luôn gặp nhiều may mắn!</p>',
                                                                                                                       'Hướng dẫn chi tiết cách đặt tượng Phật Di Lặc sao cho hợp phong thủy, mang lại nhiều may mắn và tài lộc cho gia chủ.',
                                                                                                                       TRUE, -- is_published = true
                                                                                                                       CURRENT_TIMESTAMP, -- published_at (đặt là ngày hiện tại khi publish)
                                                                                                                       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                                                                                                                      (1, -- Giả định admin user_id = 1
                                                                                                                       'Tìm Hiểu Ý Nghĩa Của Tượng Quan Công Trong Phong Thủy',
                                                                                                                       'y-nghia-tuong-quan-cong-trong-phong-thuy',
                                                                                                                       '<h1>Ý Nghĩa Phong Thủy Của Tượng Quan Công</h1><p>Tượng Quan Công không chỉ là vật trang trí mà còn mang nhiều ý nghĩa sâu sắc trong phong thủy...</p> <!-- Nội dung đầy đủ hơn cần được thêm vào -->',
                                                                                                                       'Quan Công là biểu tượng của sự trung thành, dũng cảm và bảo vệ. Tìm hiểu ý nghĩa khi đặt tượng Quan Công trong nhà.',
                                                                                                                       FALSE, -- is_published = false (đây là bản nháp)
                                                                                                                       NULL, -- published_at = NULL vì chưa publish
                                                                                                                       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- DO $$ BEGIN RAISE NOTICE 'Finished inserting initial sample data.'; END; $$;