-- =====================================================================
-- 03_seed_data.sql  —  Dữ liệu mẫu MỞ RỘNG cho hệ thống TMS
-- Chạy: mysql -u root -p tms_db < 03_seed_data.sql
-- File tự xóa dữ liệu cũ trước khi nạp, nên chạy lại được nhiều lần.
-- =====================================================================

USE tms_db;

-- Xóa sạch dữ liệu cũ + reset ID (tắt kiểm tra FK để xóa theo thứ tự bất kỳ)
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE chung_chi;
TRUNCATE TABLE diem_thi;
TRUNCATE TABLE diem_danh;
TRUNCATE TABLE phieu_thu;
TRUNCATE TABLE hoc_phi;
TRUNCATE TABLE dang_ky;
TRUNCATE TABLE lop_hoc_lich;
TRUNCATE TABLE lop_hoc;
TRUNCATE TABLE hoc_vien;
TRUNCATE TABLE khoa_hoc;
TRUNCATE TABLE giao_vien;
TRUNCATE TABLE danh_muc;
TRUNCATE TABLE xa_phuong;
TRUNCATE TABLE quan_huyen;
TRUNCATE TABLE tinh;
SET FOREIGN_KEY_CHECKS = 1;

-- ================== ĐỊA GIỚI HÀNH CHÍNH ==================
INSERT INTO tinh(id, ma, ten) VALUES
  (1,'DN','Đà Nẵng'), (2,'HN','Hà Nội'), (3,'HCM','TP Hồ Chí Minh');

INSERT INTO quan_huyen(id, tinh_id, ma, ten) VALUES
  (1,1,'HC','Hải Châu'), (2,1,'TK','Thanh Khê'), (3,1,'ST','Sơn Trà'),
  (4,2,'CG','Cầu Giấy'), (5,2,'DD','Đống Đa'),
  (6,3,'Q1','Quận 1'), (7,3,'Q3','Quận 3');

INSERT INTO xa_phuong(id, quan_huyen_id, ma, ten) VALUES
  (1,1,'TB','Thạch Bàn'), (2,1,'HT','Hòa Thuận'),
  (3,2,'AK','An Khê'), (4,2,'CG2','Chính Gián'),
  (5,3,'MA','Mân Thái'), (6,4,'DV','Dịch Vọng'),
  (7,5,'KL','Khương Liệt'), (8,6,'BN','Bến Nghé');

-- ================== DANH MỤC DÙNG CHUNG ==================
INSERT INTO danh_muc(id, loai_dm, ma, ten, thu_tu, trang_thai) VALUES
  (1,'TRINH_DO','A1','Sơ cấp A1',1,1),
  (2,'TRINH_DO','A2','Sơ cấp A2',2,1),
  (3,'TRINH_DO','B1','Trung cấp B1',3,1),
  (4,'TRINH_DO','B2','Trung cấp B2',4,1),
  (5,'TRINH_DO','C1','Cao cấp C1',5,1),
  (6,'CA_HOC','SA','Ca sáng 7h30-9h30',1,1),
  (7,'CA_HOC','CH','Ca chiều 14h-16h',2,1),
  (8,'CA_HOC','TO','Ca tối 18h-20h',3,1),
  (9,'PHONG_HOC','P101','Phòng 101',1,1),
  (10,'PHONG_HOC','P102','Phòng 102',2,1),
  (11,'PHONG_HOC','P201','Phòng 201',3,1),
  (12,'PHONG_HOC','LAB','Phòng LAB',4,1),
  (13,'HINH_THUC_TT','TM','Tiền mặt',1,1),
  (14,'HINH_THUC_TT','CK','Chuyển khoản',2,1),
  (15,'HINH_THUC_TT','THE','Quẹt thẻ',3,1);

-- ================== GIÁO VIÊN ==================
INSERT INTO giao_vien(id, ma_gv, ho_ten, chuyen_mon, trinh_do, so_nam_kn, trang_thai, ngay_vao_lam) VALUES
  (1,'GV001','Trần Văn An','Tiếng Anh','Thạc sĩ',8,1,'2018-03-01'),
  (2,'GV002','Nguyễn Thị Bình','Tiếng Anh','Cử nhân',5,1,'2020-06-15'),
  (3,'GV003','Lê Hoàng Cường','Tin học','Thạc sĩ',10,1,'2016-09-01'),
  (4,'GV004','Phạm Thị Dung','Tiếng Nhật','Cử nhân',4,1,'2021-01-10'),
  (5,'GV005','Võ Minh Đức','Tin học','Kỹ sư',6,1,'2019-08-20'),
  (6,'GV006','Hoàng Thị En','Tiếng Anh','Thạc sĩ',3,0,'2022-02-01');

-- ================== KHÓA HỌC ==================
INSERT INTO khoa_hoc(id, ma_kh, ten_kh, trinh_do_id, so_buoi, hoc_phi, mo_ta, trang_thai) VALUES
  (1,'KH0001','Tiếng Anh giao tiếp A1',1,20,3000000,'Khóa cơ bản cho người mới',1),
  (2,'KH0002','Tiếng Anh giao tiếp A2',2,24,3500000,'Nối tiếp A1',1),
  (3,'KH0003','Luyện thi B1',3,30,4500000,'Ôn thi chứng chỉ B1',1),
  (4,'KH0004','Tin học văn phòng',1,16,2500000,'Word, Excel, PowerPoint',1),
  (5,'KH0005','Lập trình Python cơ bản',2,28,5000000,'Nhập môn lập trình',1),
  (6,'KH0006','Tiếng Nhật N5',1,25,4000000,'Sơ cấp tiếng Nhật',1);

-- ================== HỌC VIÊN (20 người) ==================
INSERT INTO hoc_vien(id, ma_hv, ho_ten, gioi_tinh, ngay_sinh, email, sdt, xaphuong_id) VALUES
  (1,'HV000001','Bùi Thị An',0,'1999-04-08','hocvien01@gmail.com','0928728463',2),
  (2,'HV000002','Bùi Đình Bình',0,'2004-07-02','hocvien02@gmail.com','0913999315',2),
  (3,'HV000003','Phạm Minh Cường',0,'2003-04-23','hocvien03@gmail.com','0997226012',7),
  (4,'HV000004','Phạm Hữu Dung',1,'1995-03-23','hocvien04@gmail.com','0966722344',6),
  (5,'HV000005','Hoàng Hoàng Em',0,'2000-02-03','hocvien05@gmail.com','0960992979',2),
  (6,'HV000006','Huỳnh Quang Phúc',1,'1995-12-15','hocvien06@gmail.com','0981971316',2),
  (7,'HV000007','Dương Ngọc Giang',0,'2003-05-27','hocvien07@gmail.com','0994374605',6),
  (8,'HV000008','Đặng Minh Hà',0,'1995-11-08','hocvien08@gmail.com','0948840994',2),
  (9,'HV000009','Ngô Minh Ý',0,'2001-05-15','hocvien09@gmail.com','0995320121',6),
  (10,'HV000010','Lê Quang Khánh',1,'1998-11-09','hocvien10@gmail.com','0996977837',2),
  (11,'HV000011','Đặng Hoàng Lan',0,'1997-08-13','hocvien11@gmail.com','0946231783',4),
  (12,'HV000012','Bùi Quang Mai',0,'1998-01-26','hocvien12@gmail.com','0952339391',7),
  (13,'HV000013','Hoàng Thị Nam',0,'2004-12-11','hocvien13@gmail.com','0938538251',8),
  (14,'HV000014','Phan Hữu Oanh',0,'1999-03-08','hocvien14@gmail.com','0985345555',5),
  (15,'HV000015','Đỗ Thanh Phương',1,'2004-07-12','hocvien15@gmail.com','0939436733',3),
  (16,'HV000016','Võ Hữu Quân',0,'1995-02-05','hocvien16@gmail.com','0994214382',3),
  (17,'HV000017','Hồ Ngọc Sơn',0,'2001-07-20','hocvien17@gmail.com','0972820592',5),
  (18,'HV000018','Võ Văn Tâm',0,'2005-09-25','hocvien18@gmail.com','0945812670',6),
  (19,'HV000019','Trần Thu Uyên',1,'1997-08-01','hocvien19@gmail.com','0945351479',3),
  (20,'HV000020','Võ Thị Vy',1,'2005-09-20','hocvien20@gmail.com','0936697396',3);

-- ================== LỚP HỌC (6 lớp) ==================
INSERT INTO lop_hoc(id, ma_lop, khoa_hoc_id, giao_vien_id, phong_hoc_id, ngay_khai_giang, si_so_max, si_so, trang_thai) VALUES
  (1,'LOP0001',1,1,9,'2026-03-01',20,7,'DANG_HOC'),
  (2,'LOP0002',2,2,10,'2026-04-01',18,5,'DANG_HOC'),
  (3,'LOP0003',3,1,11,'2026-05-01',15,0,'CHUA_HOC'),
  (4,'LOP0004',4,3,12,'2026-03-15',25,6,'DANG_HOC'),
  (5,'LOP0005',5,5,12,'2026-06-01',20,0,'CHUA_HOC'),
  (6,'LOP0006',6,4,9,'2026-04-10',16,5,'DANG_HOC');

-- Lịch học của các lớp (master-detail)
INSERT INTO lop_hoc_lich(lop_hoc_id, thu, ca_hoc_id, phong_id) VALUES
  (1,2,7,9),
  (1,4,6,9),
  (1,6,8,9),
  (2,2,8,10),
  (2,4,6,10),
  (2,6,8,10),
  (3,2,7,11),
  (3,4,7,11),
  (3,6,6,11),
  (4,2,6,12),
  (4,4,7,12),
  (4,6,7,12),
  (5,2,6,12),
  (5,4,6,12),
  (5,6,6,12),
  (6,2,8,9),
  (6,4,6,9),
  (6,6,6,9);

-- ================== ĐĂNG KÝ HỌC ==================
INSERT INTO dang_ky(id, hoc_vien_id, lop_hoc_id, ngay_dk, trang_thai) VALUES
  (1,1,1,'2026-05-27 09:00:00','DA_DK'),
  (2,2,1,'2026-03-05 15:00:00','DA_DK'),
  (3,3,1,'2026-03-09 16:00:00','DA_DK'),
  (4,4,1,'2026-05-07 16:00:00','DA_DK'),
  (5,5,1,'2026-03-23 12:00:00','DA_DK'),
  (6,6,1,'2026-05-22 13:00:00','DA_DK'),
  (7,7,1,'2026-05-17 15:00:00','DA_DK'),
  (8,3,2,'2026-02-08 11:00:00','DA_DK'),
  (9,4,2,'2026-02-11 08:00:00','DA_DK'),
  (10,8,2,'2026-03-19 11:00:00','DA_DK'),
  (11,9,2,'2026-02-03 08:00:00','DA_DK'),
  (12,10,2,'2026-03-03 08:00:00','DA_DK'),
  (13,11,4,'2026-04-03 16:00:00','DA_DK'),
  (14,12,4,'2026-03-09 15:00:00','DA_DK'),
  (15,13,4,'2026-03-18 10:00:00','DA_DK'),
  (16,14,4,'2026-05-08 15:00:00','DA_DK'),
  (17,15,4,'2026-05-07 09:00:00','DA_DK'),
  (18,16,4,'2026-02-22 14:00:00','DA_DK'),
  (19,17,6,'2026-04-14 14:00:00','DA_DK'),
  (20,18,6,'2026-05-28 08:00:00','DA_DK'),
  (21,19,6,'2026-02-02 14:00:00','DA_DK'),
  (22,20,6,'2026-04-26 09:00:00','DA_DK'),
  (23,1,6,'2026-03-07 11:00:00','DA_DK');

-- ================== HỌC PHÍ (công nợ mỗi đăng ký) ==================
INSERT INTO hoc_phi(id, dang_ky_id, so_tien_phai_thu, so_tien_da_thu, trang_thai) VALUES
  (1,1,3000000,1500000,'THU_MOT_PHAN'),
  (2,2,3000000,3000000,'DA_THU_DU'),
  (3,3,3000000,3000000,'DA_THU_DU'),
  (4,4,3000000,1500000,'THU_MOT_PHAN'),
  (5,5,3000000,0,'CHUA_THU'),
  (6,6,3000000,3000000,'DA_THU_DU'),
  (7,7,3000000,0,'CHUA_THU'),
  (8,8,3500000,0,'CHUA_THU'),
  (9,9,3500000,3500000,'DA_THU_DU'),
  (10,10,3500000,1750000,'THU_MOT_PHAN'),
  (11,11,3500000,1750000,'THU_MOT_PHAN'),
  (12,12,3500000,3500000,'DA_THU_DU'),
  (13,13,2500000,2500000,'DA_THU_DU'),
  (14,14,2500000,0,'CHUA_THU'),
  (15,15,2500000,2500000,'DA_THU_DU'),
  (16,16,2500000,1250000,'THU_MOT_PHAN'),
  (17,17,2500000,1250000,'THU_MOT_PHAN'),
  (18,18,2500000,0,'CHUA_THU'),
  (19,19,4000000,0,'CHUA_THU'),
  (20,20,4000000,4000000,'DA_THU_DU'),
  (21,21,4000000,4000000,'DA_THU_DU'),
  (22,22,4000000,4000000,'DA_THU_DU'),
  (23,23,4000000,0,'CHUA_THU');

-- ================== PHIẾU THU ==================
INSERT INTO phieu_thu(id, hoc_phi_id, so_tien, hinh_thuc_tt_id, ngay_thu, nguoi_thu) VALUES
  (1,1,1500000,15,'2026-06-10 14:00:00','Thu ngân B'),
  (2,2,3000000,13,'2026-04-07 12:00:00','Thu ngân A'),
  (3,3,3000000,13,'2026-03-24 13:00:00','Thu ngân A'),
  (4,4,1500000,13,'2026-06-17 16:00:00','Thu ngân A'),
  (5,6,3000000,13,'2026-03-28 10:00:00','Thu ngân A'),
  (6,9,3500000,15,'2026-04-13 09:00:00','Thu ngân A'),
  (7,10,1750000,14,'2026-03-20 09:00:00','Thu ngân B'),
  (8,11,1750000,13,'2026-05-07 13:00:00','Thu ngân B'),
  (9,12,3500000,14,'2026-06-05 12:00:00','Thu ngân B'),
  (10,13,2500000,15,'2026-03-01 15:00:00','Thu ngân A'),
  (11,15,2500000,15,'2026-03-18 11:00:00','Thu ngân B'),
  (12,16,1250000,13,'2026-04-12 09:00:00','Thu ngân B'),
  (13,17,1250000,15,'2026-05-06 15:00:00','Thu ngân B'),
  (14,20,4000000,14,'2026-03-22 16:00:00','Thu ngân A'),
  (15,21,4000000,13,'2026-04-09 09:00:00','Thu ngân A'),
  (16,22,4000000,13,'2026-05-10 17:00:00','Thu ngân B');

-- ================== ĐIỂM DANH (lớp 1 & 4, 5 buổi đầu) ==================
INSERT INTO diem_danh(lop_hoc_id, buoi_so, hoc_vien_id, ngay, trang_thai, ghi_chu) VALUES
  (1,1,1,'2026-03-03','CO_MAT',''),
  (1,1,2,'2026-03-03','TRE',''),
  (1,1,3,'2026-03-03','TRE',''),
  (1,1,4,'2026-03-03','CO_MAT',''),
  (1,1,5,'2026-03-03','VANG',''),
  (1,1,6,'2026-03-03','CO_MAT',''),
  (1,1,7,'2026-03-03','CO_MAT',''),
  (1,2,1,'2026-03-06','CO_MAT',''),
  (1,2,2,'2026-03-06','CO_MAT',''),
  (1,2,3,'2026-03-06','TRE',''),
  (1,2,4,'2026-03-06','CO_MAT',''),
  (1,2,5,'2026-03-06','CO_MAT',''),
  (1,2,6,'2026-03-06','CO_MAT',''),
  (1,2,7,'2026-03-06','CO_MAT',''),
  (1,3,1,'2026-03-09','CO_MAT',''),
  (1,3,2,'2026-03-09','CO_MAT',''),
  (1,3,3,'2026-03-09','TRE',''),
  (1,3,4,'2026-03-09','CO_MAT',''),
  (1,3,5,'2026-03-09','CO_MAT',''),
  (1,3,6,'2026-03-09','TRE',''),
  (1,3,7,'2026-03-09','CO_MAT',''),
  (1,4,1,'2026-03-12','VANG',''),
  (1,4,2,'2026-03-12','TRE',''),
  (1,4,3,'2026-03-12','CO_MAT',''),
  (1,4,4,'2026-03-12','VANG',''),
  (1,4,5,'2026-03-12','CO_MAT',''),
  (1,4,6,'2026-03-12','CO_MAT',''),
  (1,4,7,'2026-03-12','CO_MAT',''),
  (1,5,1,'2026-03-15','TRE',''),
  (1,5,2,'2026-03-15','CO_MAT',''),
  (1,5,3,'2026-03-15','VANG',''),
  (1,5,4,'2026-03-15','CO_MAT',''),
  (1,5,5,'2026-03-15','CO_MAT',''),
  (1,5,6,'2026-03-15','VANG',''),
  (1,5,7,'2026-03-15','VANG',''),
  (4,1,11,'2026-03-03','CO_MAT',''),
  (4,1,12,'2026-03-03','CO_MAT',''),
  (4,1,13,'2026-03-03','CO_MAT',''),
  (4,1,14,'2026-03-03','CO_MAT',''),
  (4,1,15,'2026-03-03','CO_MAT',''),
  (4,1,16,'2026-03-03','CO_MAT',''),
  (4,2,11,'2026-03-06','CO_MAT',''),
  (4,2,12,'2026-03-06','CO_MAT',''),
  (4,2,13,'2026-03-06','CO_MAT',''),
  (4,2,14,'2026-03-06','TRE',''),
  (4,2,15,'2026-03-06','CO_MAT',''),
  (4,2,16,'2026-03-06','TRE',''),
  (4,3,11,'2026-03-09','CO_MAT',''),
  (4,3,12,'2026-03-09','CO_MAT',''),
  (4,3,13,'2026-03-09','VANG',''),
  (4,3,14,'2026-03-09','CO_MAT',''),
  (4,3,15,'2026-03-09','VANG',''),
  (4,3,16,'2026-03-09','TRE',''),
  (4,4,11,'2026-03-12','CO_MAT',''),
  (4,4,12,'2026-03-12','CO_MAT',''),
  (4,4,13,'2026-03-12','CO_MAT',''),
  (4,4,14,'2026-03-12','CO_MAT',''),
  (4,4,15,'2026-03-12','CO_MAT',''),
  (4,4,16,'2026-03-12','CO_MAT',''),
  (4,5,11,'2026-03-15','CO_MAT',''),
  (4,5,12,'2026-03-15','TRE',''),
  (4,5,13,'2026-03-15','CO_MAT',''),
  (4,5,14,'2026-03-15','CO_MAT',''),
  (4,5,15,'2026-03-15','TRE',''),
  (4,5,16,'2026-03-15','TRE','');

-- ================== ĐIỂM THI ==================
INSERT INTO diem_thi(id, dang_ky_id, diem_gk, diem_ck, diem_tk, xep_loai) VALUES
  (1,1,8.9,5.6,6.92,'Khá'),
  (2,2,8.7,4.6,6.24,'Trung bình'),
  (3,3,9.2,9.2,9.2,'Giỏi'),
  (4,4,5.3,8.9,7.46,'Khá'),
  (5,5,6.8,5.8,6.2,'Trung bình'),
  (6,6,8.8,5.4,6.76,'Khá'),
  (7,7,4.1,5.2,4.76,'Yếu'),
  (8,8,6.0,9.2,7.92,'Khá'),
  (9,9,9.8,5.7,7.34,'Khá'),
  (10,10,7.8,6.4,6.96,'Khá'),
  (11,11,9.9,7.2,8.28,'Giỏi'),
  (12,12,9.6,4.7,6.66,'Khá'),
  (13,13,9.8,5.1,6.98,'Khá'),
  (14,14,9.8,5.6,7.28,'Khá'),
  (15,15,4.7,6.6,5.84,'Trung bình'),
  (16,16,8.4,5.9,6.9,'Khá'),
  (17,17,7.6,7.1,7.3,'Khá'),
  (18,18,6.3,7.5,7.02,'Khá'),
  (19,19,5.5,8.3,7.18,'Khá'),
  (20,20,4.0,9.6,7.36,'Khá'),
  (21,21,7.2,8.3,7.86,'Khá'),
  (22,22,8.5,8.0,8.2,'Giỏi'),
  (23,23,6.2,4.4,5.12,'Trung bình');

-- ================== KẾT QUẢ ==================
SELECT 'Đã nạp dữ liệu mẫu mở rộng: 20 học viên, 6 lớp, nhiều đăng ký/học phí/điểm' AS ket_qua;
SELECT
  (SELECT COUNT(*) FROM hoc_vien) AS so_hoc_vien,
  (SELECT COUNT(*) FROM lop_hoc)  AS so_lop,
  (SELECT COUNT(*) FROM dang_ky)  AS so_dang_ky,
  (SELECT COUNT(*) FROM phieu_thu) AS so_phieu_thu,
  (SELECT COUNT(*) FROM diem_danh) AS so_diem_danh,
  (SELECT COUNT(*) FROM diem_thi)  AS so_diem_thi;
