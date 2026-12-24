-- =====================================================================
-- TMS - DỮ LIỆU MẪU (nghiệp vụ). Chạy sau 01_schema + 02_procedures.
-- Idempotent: xoá dữ liệu nghiệp vụ cũ rồi nạp lại (giữ nguyên danh_muc + địa giới ở 01).
-- =====================================================================
USE tms_db;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;
DELETE FROM chung_chi;
DELETE FROM diem_thi;
DELETE FROM diem_danh;
DELETE FROM phieu_thu;
DELETE FROM hoc_phi;
DELETE FROM dang_ky;
DELETE FROM lop_hoc_lich;
DELETE FROM lop_hoc;
DELETE FROM hoc_vien;
DELETE FROM khoa_hoc;
DELETE FROM giao_vien;
SET FOREIGN_KEY_CHECKS = 1;

-- ---- Giáo viên ----
INSERT INTO giao_vien (id, ma_gv, ho_ten, chuyen_mon, trinh_do_id, so_nam_kn, trang_thai, ngay_vao_lam) VALUES
 (1,'GV0001','Nguyễn Văn An','Tiếng Anh',3,8,1,'2018-01-10'),
 (2,'GV0002','Trần Thị Bình','Tin học',2,5,1,'2020-03-01'),
 (3,'GV0003','Lê Văn Cường','Tiếng Anh',4,10,1,'2015-09-01'),
 (4,'GV0004','Phạm Thị Dung','Tiếng Nhật',2,3,1,'2022-06-15'),
 (5,'GV0005','Hoàng Văn Em','Tin học',1,2,0,'2023-01-01');

-- ---- Khóa học ----
INSERT INTO khoa_hoc (id, ma_kh, ten_kh, trinh_do_id, so_buoi, hoc_phi, mo_ta, trang_thai) VALUES
 (1,'KH0001','Tiếng Anh A1',1,20,2000000,'Khoá tiếng Anh cơ bản cho người mới bắt đầu.',1),
 (2,'KH0002','Tiếng Anh B1',3,24,3000000,'Khoá tiếng Anh trung cấp, luyện giao tiếp.',1),
 (3,'KH0003','Tin học văn phòng',2,16,1800000,'Word, Excel, PowerPoint theo chuẩn.',1),
 (4,'KH0004','Lập trình Python',2,30,4500000,'Python từ cơ bản đến hướng đối tượng.',1),
 (5,'KH0005','Tiếng Nhật N5',1,28,3500000,'Sơ cấp tiếng Nhật, luyện thi JLPT N5.',1);

-- ---- Học viên ----
INSERT INTO hoc_vien (id, ma_hv, ho_ten, gioi_tinh, ngay_sinh, email, sdt, dia_chi, xaphuong_id, nguoi_tao) VALUES
 (1,'HV000001','Nguyễn Thị Hoa',2,'2001-05-20','hoa.nt@mail.com','0901000001','12 Trúc Bạch',2,'admin'),
 (2,'HV000002','Trần Văn Khôi',1,'2000-02-15','khoi.tv@mail.com','0901000002','5 Phúc Xá',1,'admin'),
 (3,'HV000003','Lê Thị Lan',2,'2002-11-03','lan.lt@mail.com','0901000003','20 Hàng Bạc',3,'admin'),
 (4,'HV000004','Phạm Minh Nhật',1,'1999-07-30','nhat.pm@mail.com','0901000004','8 Bến Nghé',4,'admin'),
 (5,'HV000005','Đỗ Thị Oanh',2,'2003-01-12','oanh.dt@mail.com','0901000005','15 Phúc Xá',1,'admin'),
 (6,'HV000006','Vũ Văn Phong',1,'2001-09-25','phong.vv@mail.com','0901000006','3 Trúc Bạch',2,'admin'),
 (7,'HV000007','Bùi Thị Quyên',2,'2000-04-18','quyen.bt@mail.com','0901000007','9 Hàng Bạc',3,'admin'),
 (8,'HV000008','Đặng Văn Sơn',1,'2002-06-06','son.dv@mail.com','0901000008','1 Bến Nghé',4,'admin'),
 (9,'HV000009','Ngô Thị Trang',2,'2001-12-22','trang.nt@mail.com','0901000009','7 Phúc Xá',1,'admin'),
 (10,'HV000010','Hồ Văn Uy',1,'2000-08-08','uy.hv@mail.com','0901000010','4 Hàng Bạc',3,'admin');

-- ---- Lớp học + lịch ----
INSERT INTO lop_hoc (id, ma_lop, khoa_hoc_id, giao_vien_id, phong_hoc_id, ngay_khai_giang, si_so_max, si_so, trang_thai) VALUES
 (1,'L0001',1,1,8,'2026-01-05',25,4,'DANG_HOC'),
 (2,'L0002',2,3,9,'2026-02-01',20,3,'DANG_HOC'),
 (3,'L0003',3,2,8,'2026-01-15',30,2,'MO_DK'),
 (4,'L0004',4,2,9,'2026-03-01',20,0,'MO_DK');

INSERT INTO lop_hoc_lich (lop_hoc_id, thu, ca_hoc_id, phong_id) VALUES
 (1,2,5,8),(1,4,5,8),
 (2,3,6,9),(2,6,6,9),
 (3,7,5,8);

-- ---- Đăng ký (lop1: hv1-4, lop2: hv5-7, lop3: hv8-9) ----
INSERT INTO dang_ky (id, hoc_vien_id, lop_hoc_id, ngay_dk, trang_thai, nguoi_tao) VALUES
 (1,1,1,'2026-01-02 09:00:00','HOAN_THANH','admin'),
 (2,2,1,'2026-01-02 09:10:00','DANG_HOC','admin'),
 (3,3,1,'2026-01-03 10:00:00','DANG_HOC','admin'),
 (4,4,1,'2026-01-03 10:20:00','DANG_HOC','admin'),
 (5,5,2,'2026-01-28 14:00:00','DANG_HOC','admin'),
 (6,6,2,'2026-01-28 14:15:00','DANG_HOC','admin'),
 (7,7,2,'2026-01-29 15:00:00','DANG_HOC','admin'),
 (8,8,3,'2026-01-10 08:00:00','DANG_HOC','admin'),
 (9,9,3,'2026-01-10 08:30:00','DANG_HOC','admin');

-- ---- Học phí (phai_thu theo khóa; da_thu đa dạng trạng thái) ----
INSERT INTO hoc_phi (id, dang_ky_id, so_tien_phai_thu, so_tien_da_thu, trang_thai) VALUES
 (1,1,2000000,2000000,'DA_THU_DU'),
 (2,2,2000000,1000000,'THU_MOT_PHAN'),
 (3,3,2000000,0,'CHUA_THU'),
 (4,4,2000000,2000000,'DA_THU_DU'),
 (5,5,3000000,3000000,'DA_THU_DU'),
 (6,6,3000000,1500000,'THU_MOT_PHAN'),
 (7,7,3000000,0,'CHUA_THU'),
 (8,8,1800000,1800000,'DA_THU_DU'),
 (9,9,1800000,900000,'THU_MOT_PHAN');

-- ---- Phiếu thu (trải nhiều tháng cho báo cáo doanh thu) ----
INSERT INTO phieu_thu (hoc_phi_id, so_tien, hinh_thuc_tt_id, ngay_thu, nguoi_thu) VALUES
 (1,2000000,10,'2026-01-05 09:00:00','thungan'),
 (2,1000000,11,'2026-01-06 09:00:00','thungan'),
 (4,2000000,10,'2026-01-07 09:00:00','thungan'),
 (5,3000000,11,'2026-02-02 10:00:00','thungan'),
 (6,1500000,10,'2026-02-03 10:00:00','thungan'),
 (8,1800000,10,'2026-01-16 08:00:00','thungan'),
 (9,900000,11,'2026-01-17 08:00:00','thungan');

-- ---- Điểm danh lớp 1 (buổi 1-3, hv1-4). Một số VANG/TRE nhưng <=20% ----
INSERT INTO diem_danh (lop_hoc_id, buoi_so, hoc_vien_id, ngay, trang_thai, ghi_chu) VALUES
 (1,1,1,'2026-01-05','CO_MAT',NULL),(1,1,2,'2026-01-05','CO_MAT',NULL),(1,1,3,'2026-01-05','TRE','Đến muộn 10p'),(1,1,4,'2026-01-05','CO_MAT',NULL),
 (1,2,1,'2026-01-07','CO_MAT',NULL),(1,2,2,'2026-01-07','VANG','Nghỉ ốm'),(1,2,3,'2026-01-07','CO_MAT',NULL),(1,2,4,'2026-01-07','CO_MAT',NULL),
 (1,3,1,'2026-01-12','CO_MAT',NULL),(1,3,2,'2026-01-12','CO_MAT',NULL),(1,3,3,'2026-01-12','CO_MAT',NULL),(1,3,4,'2026-01-12','CO_MAT',NULL);

-- ---- Điểm thi lớp 1 (diem_tk = gk*0.4 + ck*0.6) ----
INSERT INTO diem_thi (dang_ky_id, diem_gk, diem_ck, diem_tk, xep_loai) VALUES
 (1,8.00,9.00,8.60,'Giỏi'),
 (2,6.00,7.00,6.60,'Khá'),
 (3,5.00,5.00,5.00,'Trung bình'),
 (4,9.00,9.00,9.00,'Giỏi');

-- ---- Chứng chỉ (cấp cho dk1 - đã đạt điểm & chuyên cần) ----
INSERT INTO chung_chi (id, ma_cc, dang_ky_id, ngay_cap, xep_loai, file_pdf, nguoi_ky) VALUES
 (1,'CC202601050001',1,'2026-04-01','Giỏi',NULL,'Hiệu trưởng');
