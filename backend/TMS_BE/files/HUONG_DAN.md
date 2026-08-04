# Hướng dẫn tạo CSDL TMS trên MySQL

## 1. Cài MySQL 8.x trên Windows

1. Tải **MySQL Installer** tại https://dev.mysql.com/downloads/installer/
2. Chọn **MySQL Installer (mysql-installer-community)**.
3. Trong quá trình cài, chọn **Server only** hoặc **Developer Default**.
4. Đặt mật khẩu cho tài khoản `root` (nhớ kỹ mật khẩu này).
5. Cài kèm **MySQL Workbench** (giao diện đồ họa để chạy SQL) — rất nên có khi mới học.

Kiểm tra cài đặt (mở Command Prompt):
```
mysql --version
```

## 2. Thứ tự chạy các file (rất quan trọng)

Chạy đúng thứ tự vì file sau phụ thuộc file trước:

| Thứ tự | File | Chạy bằng tài khoản | Mục đích |
|--------|------|--------------------|----------|
| 1 | `00_setup.sql` | **root** | Tạo database + user |
| 2 | `01_schema.sql` | tms_user | Tạo bảng |
| 3 | `02_procedures.sql` | tms_user | Tạo stored procedures |
| 4 | `03_seed_data.sql` | tms_user | Nạp dữ liệu mẫu (tùy chọn) |

## 3. Cách A — Chạy bằng dòng lệnh (Command Prompt)

Mở Command Prompt, `cd` vào thư mục chứa các file `.sql`, rồi chạy lần lượt:

```bat
mysql -u root -p < 00_setup.sql
mysql -u tms_user -p tms_db < 01_schema.sql
mysql -u tms_user -p tms_db < 02_procedures.sql
mysql -u tms_user -p tms_db < 03_seed_data.sql
```

Mỗi lệnh sẽ hỏi mật khẩu. File 1 dùng mật khẩu **root**; các file sau dùng mật khẩu **tms_user** (mặc định `123456` trong file setup — nên đổi khi triển khai thật).

## 4. Cách B — Chạy bằng MySQL Workbench (dễ cho người mới)

1. Mở Workbench, kết nối vào `localhost` bằng tài khoản `root`.
2. **File → Open SQL Script** → chọn `00_setup.sql` → bấm nút ⚡ (Execute) để chạy.
3. Mở tiếp `01_schema.sql`, `02_procedures.sql`, `03_seed_data.sql` và chạy lần lượt.
4. Bên trái, refresh phần **Schemas** → thấy `tms_db` với các bảng và Stored Procedures.

> Lưu ý: khi chạy file procedures trong Workbench, nó tự hiểu `DELIMITER $$` nên
> không cần chỉnh gì thêm.

## 5. Kiểm tra kết quả

Chạy vài lệnh test trong Workbench hoặc command line:

```sql
USE tms_db;

-- Xem danh sách bảng
SHOW TABLES;

-- Xem danh sách stored procedures
SHOW PROCEDURE STATUS WHERE Db = 'tms_db';

-- Test 1: lấy danh mục trình độ
CALL sp_danhmuc_list_by_loai('TRINH_DO');

-- Test 2: đăng ký học (transaction) — HV id=1 vào lớp id=1
CALL sp_dangky_enroll(1, 1, @dkId, @hpId);
SELECT @dkId AS dang_ky_id, @hpId AS hoc_phi_id;

-- Test 3: nhập điểm và xem xếp loại
CALL sp_diemthi_nhap(@dkId, 7.5, 8.0);

-- Test 4: thống kê doanh thu
CALL sp_doanhthu_thongke('2026-01-01', '2026-12-31');
```

## 6. Khi cần chạy lại từ đầu

`00_setup.sql` có lệnh `DROP DATABASE IF EXISTS tms_db` nên nếu chạy lại
sẽ **xóa sạch dữ liệu cũ** và tạo mới. Cẩn thận với dữ liệu thật.

## 7. Bảng đối chiếu kỹ thuật đã cài trong procedures

| Đối tượng | Procedure minh họa | Kỹ thuật MySQL |
|-----------|-------------------|----------------|
| DanhMuc | sp_danhmuc_create/delete | SIGNAL, UNIQUE, chặn xóa |
| HocVien | sp_hocvien_search | LIMIT offset,count + OUT p_total |
| GiaoVien | sp_giaovien_doi_trangthai | IF EXISTS + SIGNAL |
| KhoaHoc | sp_khoahoc_create | DECIMAL, LONGTEXT |
| LopHoc | sp_lophoc_create/get_detail | JSON_TABLE, nhiều result set |
| DangKyHoc | sp_dangky_enroll | START TRANSACTION/COMMIT/ROLLBACK |
| HocPhi | sp_doanhthu_thongke | SUM, GROUP BY |
| DiemDanh | sp_diemdanh_batch | INSERT...ON DUPLICATE KEY, JSON_TABLE |
| DiemThi | sp_diemthi_nhap | CASE xếp loại, validate miền |
| ChungChi | sp_chungchi_cap | LONGBLOB (FROM_BASE64), JOIN điều kiện |
