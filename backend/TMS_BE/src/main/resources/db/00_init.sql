-- =====================================================================
-- TMS - Khởi tạo database + user (chạy 1 lần bằng tài khoản root)
-- mysql -u root -p < 00_init.sql
-- =====================================================================
CREATE DATABASE IF NOT EXISTS tms_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- User khớp mặc định trong application.yml (DB_USER=tms_user, DB_PWD=tuxa)
CREATE USER IF NOT EXISTS 'tms_user'@'localhost' IDENTIFIED BY 'tuxa';
CREATE USER IF NOT EXISTS 'tms_user'@'%'         IDENTIFIED BY 'tuxa';
GRANT ALL PRIVILEGES ON tms_db.* TO 'tms_user'@'localhost';
GRANT ALL PRIVILEGES ON tms_db.* TO 'tms_user'@'%';
FLUSH PRIVILEGES;
