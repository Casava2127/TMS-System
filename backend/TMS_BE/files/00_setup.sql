-- =====================================================================
-- 00_setup.sql  —  Tạo database và user cho hệ thống TMS
-- Chạy bằng tài khoản root:  mysql -u root -p < 00_setup.sql
-- =====================================================================

-- Xoá nếu đã tồn tại (cẩn thận khi chạy lại — sẽ mất dữ liệu cũ)
DROP DATABASE IF EXISTS tms_db;

-- Tạo database với charset UTF-8 (hỗ trợ tiếng Việt có dấu)
CREATE DATABASE tms_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Tạo user riêng cho ứng dụng (khớp application.yml: tms_user)
-- Đổi mật khẩu '123456' thành mật khẩu thật khi triển khai
-- về bản chất là tạo 2 hình thức truy cập DB này, 1 cái trên chính máy triển khai DB này, 1 cái là từ xa
-- Trong hầu hết trường hợp, chỉ 'tms_user'@'%' là đủ – vì % đại diện cho bất kỳ host nào, bao gồm cả localhost. 
-- Nhưng script tạo thêm 'tms_user'@'localhost' để phòng tránh các tình huống đặc biệt khiến kết nối từ localhost bị từ chối dù đã có %

-- MySQL xác thực user dựa trên cặp (user, host) và có thứ tự ưu tiên:
-- Host càng cụ thể (ví dụ localhost) được ưu tiên khớp trước.
-- Host % (khớp mọi host) bị ưu tiên thấp nhấ
CREATE USER IF NOT EXISTS 'tms_user'@'localhost' IDENTIFIED BY 'maychu';
CREATE USER IF NOT EXISTS 'tms_user'@'%'        IDENTIFIED BY 'tuxa';

-- Bạn chỉ tạo 'tms_user'@'%' và chưa tạo 'tms_user'@'localhost'.
-- Từ máy chủ MySQL, bạn kết nối bằng lệnh:
-- bash
-- mysql -u tms_user -p -h localhost
-- MySQL thấy kết nối đến từ localhost, liền quét các user có host = localhost:
-- Thấy ''@'localhost' (user rỗng, không cần mật khẩu).
-- Nhưng tên user kết nối là tms_user → không khớp với user rỗng, MySQL từ chối luôn mà không thèm kiểm tra 'tms_user'@'%' nữa!
-- Kết quả: Access denied, dù bạn nhập đúng mật khẩu.
-- -> “MySQL khớp host càng cụ thể càng ưu tiên. Nếu có bất kỳ user nào (kể cả user rỗng) chiếm mất host localhost, thì tms_user@% sẽ không bao giờ được kiểm tra khi kết nối từ localhost,
-- dẫn đến từ chối đăng nhập. Vì thế phải tạo thêm tms_user@localhost để giành lại quyền ưu tiên cao nhất.

-- Cấp toàn quyền trên database tms_db cho user này
GRANT ALL PRIVILEGES ON tms_db.* TO 'tms_user'@'localhost';
GRANT ALL PRIVILEGES ON tms_db.* TO 'tms_user'@'%';

-- Quan trọng: cho phép user tạo/gọi stored procedure
GRANT CREATE ROUTINE, ALTER ROUTINE, EXECUTE ON tms_db.* TO 'tms_user'@'localhost';
GRANT CREATE ROUTINE, ALTER ROUTINE, EXECUTE ON tms_db.* TO 'tms_user'@'%';

FLUSH PRIVILEGES;

SELECT 'Database tms_db và user tms_user đã được tạo thành công' AS ket_qua;



ALTER USER 'tms_user'@'%'         IDENTIFIED WITH mysql_native_password BY 'tuxa';
ALTER USER 'tms_user'@'localhost' IDENTIFIED WITH mysql_native_password BY 'maychu';
FLUSH PRIVILEGES;
SELECT user, host, plugin FROM mysql.user WHERE user = 'tms_user';