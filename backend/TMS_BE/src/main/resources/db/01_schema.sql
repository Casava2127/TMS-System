-- =====================================================================
-- TMS - Training Management System : SCHEMA + SEED (MySQL 8.x)
-- Chạy: mysql -u root -p tms_db < 01_schema.sql
-- Toàn bộ NGHIỆP VỤ nằm ở Stored Procedure (xem 02_procedures.sql).
-- =====================================================================
CREATE DATABASE IF NOT EXISTS tms_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tms_db;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS chung_chi;
DROP TABLE IF EXISTS diem_thi;
DROP TABLE IF EXISTS diem_danh;
DROP TABLE IF EXISTS phieu_thu;
DROP TABLE IF EXISTS hoc_phi;
DROP TABLE IF EXISTS dang_ky;
DROP TABLE IF EXISTS lop_hoc_lich;
DROP TABLE IF EXISTS lop_hoc;
DROP TABLE IF EXISTS khoa_hoc;
DROP TABLE IF EXISTS giao_vien;
DROP TABLE IF EXISTS hoc_vien;
DROP TABLE IF EXISTS xa_phuong;
DROP TABLE IF EXISTS quan_huyen;
DROP TABLE IF EXISTS tinh;
DROP TABLE IF EXISTS danh_muc;

SET FOREIGN_KEY_CHECKS = 1;

-- ĐT1: Danh mục dùng chung (TRINH_DO, CA_HOC, PHONG_HOC, HINH_THUC_TT ...)
CREATE TABLE danh_muc (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  loai_dm     VARCHAR(50)  NOT NULL,
  ma          VARCHAR(50)  NOT NULL,
  ten         VARCHAR(200) NOT NULL,
  thu_tu      INT          DEFAULT 0,
  trang_thai  TINYINT      DEFAULT 1,
  UNIQUE KEY uq_danhmuc (loai_dm, ma)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Địa giới 3 cấp (cascading dropdown cho Học viên)
CREATE TABLE tinh (
  id   INT AUTO_INCREMENT PRIMARY KEY,
  ma   VARCHAR(20),
  ten  VARCHAR(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE quan_huyen (
  id       INT AUTO_INCREMENT PRIMARY KEY,
  tinh_id  INT NOT NULL,
  ma       VARCHAR(20),
  ten      VARCHAR(100) NOT NULL,
  CONSTRAINT fk_qh_tinh FOREIGN KEY (tinh_id) REFERENCES tinh(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE xa_phuong (
  id             INT AUTO_INCREMENT PRIMARY KEY,
  quan_huyen_id  INT NOT NULL,
  ma             VARCHAR(20),
  ten            VARCHAR(100) NOT NULL,
  CONSTRAINT fk_xp_qh FOREIGN KEY (quan_huyen_id) REFERENCES quan_huyen(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ĐT2: Học viên
CREATE TABLE hoc_vien (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  ma_hv        VARCHAR(50)  UNIQUE,
  ho_ten       VARCHAR(200) NOT NULL,
  gioi_tinh    TINYINT,
  ngay_sinh    DATE,
  email        VARCHAR(150),
  sdt          VARCHAR(20),
  dia_chi      VARCHAR(300),
  xaphuong_id  INT,
  anh_url      VARCHAR(500),
  ngay_tao     DATETIME DEFAULT CURRENT_TIMESTAMP,
  nguoi_tao    VARCHAR(100),
  CONSTRAINT fk_hv_xp FOREIGN KEY (xaphuong_id) REFERENCES xa_phuong(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ĐT3: Giáo viên (trang_thai: 1=Đang làm, 0=Nghỉ)
CREATE TABLE giao_vien (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  ma_gv         VARCHAR(50)  UNIQUE,
  ho_ten        VARCHAR(200) NOT NULL,
  chuyen_mon    VARCHAR(200),
  trinh_do_id   INT,
  so_nam_kn     INT DEFAULT 0,
  trang_thai    TINYINT DEFAULT 1,
  ngay_vao_lam  DATE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ĐT4: Khóa học (hoc_phi DECIMAL, mo_ta LONGTEXT đã jsoup-sanitize)
CREATE TABLE khoa_hoc (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  ma_kh        VARCHAR(50)  UNIQUE,
  ten_kh       VARCHAR(200) NOT NULL,
  trinh_do_id  INT,
  so_buoi      INT,
  hoc_phi      DECIMAL(12,0) DEFAULT 0,
  mo_ta        LONGTEXT,
  trang_thai   TINYINT DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ĐT5: Lớp học + lịch học (trang_thai: MO_DK, DANG_HOC, KET_THUC)
CREATE TABLE lop_hoc (
  id               INT AUTO_INCREMENT PRIMARY KEY,
  ma_lop           VARCHAR(50) UNIQUE,
  khoa_hoc_id      INT NOT NULL,
  giao_vien_id     INT NOT NULL,
  phong_hoc_id     INT,
  ngay_khai_giang  DATE,
  si_so_max        INT DEFAULT 0,
  si_so            INT DEFAULT 0,
  trang_thai       VARCHAR(20) DEFAULT 'MO_DK',
  CONSTRAINT fk_lh_kh FOREIGN KEY (khoa_hoc_id)  REFERENCES khoa_hoc(id),
  CONSTRAINT fk_lh_gv FOREIGN KEY (giao_vien_id) REFERENCES giao_vien(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE lop_hoc_lich (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  lop_hoc_id  INT NOT NULL,
  thu         INT,
  ca_hoc_id   INT,
  phong_id    INT,
  CONSTRAINT fk_lhl_lh FOREIGN KEY (lop_hoc_id) REFERENCES lop_hoc(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ĐT6: Đăng ký học (trang_thai: DANG_HOC, HUY, HOAN_THANH)
CREATE TABLE dang_ky (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  hoc_vien_id  INT NOT NULL,
  lop_hoc_id   INT NOT NULL,
  ngay_dk      DATETIME DEFAULT CURRENT_TIMESTAMP,
  trang_thai   VARCHAR(20) DEFAULT 'DANG_HOC',
  nguoi_tao    VARCHAR(100),
  UNIQUE KEY uq_dangky (hoc_vien_id, lop_hoc_id),
  CONSTRAINT fk_dk_hv FOREIGN KEY (hoc_vien_id) REFERENCES hoc_vien(id),
  CONSTRAINT fk_dk_lh FOREIGN KEY (lop_hoc_id)  REFERENCES lop_hoc(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ĐT7: Học phí + phiếu thu (trang_thai: CHUA_THU, THU_MOT_PHAN, DA_THU_DU)
CREATE TABLE hoc_phi (
  id                INT AUTO_INCREMENT PRIMARY KEY,
  dang_ky_id        INT NOT NULL,
  so_tien_phai_thu  DECIMAL(14,2) DEFAULT 0,
  so_tien_da_thu    DECIMAL(14,2) DEFAULT 0,
  trang_thai        VARCHAR(20) DEFAULT 'CHUA_THU',
  CONSTRAINT fk_hp_dk FOREIGN KEY (dang_ky_id) REFERENCES dang_ky(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE phieu_thu (
  id               INT AUTO_INCREMENT PRIMARY KEY,
  hoc_phi_id       INT NOT NULL,
  so_tien          DECIMAL(14,2) NOT NULL,
  hinh_thuc_tt_id  INT,
  ngay_thu         DATETIME DEFAULT CURRENT_TIMESTAMP,
  nguoi_thu        VARCHAR(100),
  CONSTRAINT fk_pt_hp FOREIGN KEY (hoc_phi_id) REFERENCES hoc_phi(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ĐT8: Điểm danh (upsert theo lop+buoi+hoc_vien)
CREATE TABLE diem_danh (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  lop_hoc_id   INT NOT NULL,
  buoi_so      INT NOT NULL,
  hoc_vien_id  INT NOT NULL,
  ngay         DATE,
  trang_thai   ENUM('CO_MAT','VANG','TRE') DEFAULT 'CO_MAT',
  ghi_chu      VARCHAR(300),
  UNIQUE KEY uq_diemdanh (lop_hoc_id, buoi_so, hoc_vien_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ĐT9: Điểm thi (1 đăng ký 1 bảng điểm)
CREATE TABLE diem_thi (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  dang_ky_id  INT NOT NULL UNIQUE,
  diem_gk     DECIMAL(4,2),
  diem_ck     DECIMAL(4,2),
  diem_tk     DECIMAL(4,2),
  xep_loai    VARCHAR(20),
  CONSTRAINT fk_dt_dk FOREIGN KEY (dang_ky_id) REFERENCES dang_ky(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ĐT10: Chứng chỉ (file_pdf LONGBLOB)
CREATE TABLE chung_chi (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  ma_cc       VARCHAR(50) UNIQUE,
  dang_ky_id  INT NOT NULL,
  ngay_cap    DATE,
  xep_loai    VARCHAR(20),
  file_pdf    LONGBLOB,
  nguoi_ky    VARCHAR(100),
  CONSTRAINT fk_cc_dk FOREIGN KEY (dang_ky_id) REFERENCES dang_ky(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================================
-- SEED dữ liệu tối thiểu để test
-- =====================================================================
INSERT INTO danh_muc (loai_dm, ma, ten, thu_tu) VALUES
  ('TRINH_DO','A1','Sơ cấp A1',1),
  ('TRINH_DO','A2','Sơ cấp A2',2),
  ('TRINH_DO','B1','Trung cấp B1',3),
  ('TRINH_DO','B2','Trung cấp B2',4),
  ('CA_HOC','SANG','Ca sáng (8h-10h)',1),
  ('CA_HOC','CHIEU','Ca chiều (14h-16h)',2),
  ('CA_HOC','TOI','Ca tối (18h-20h)',3),
  ('PHONG_HOC','P101','Phòng 101',1),
  ('PHONG_HOC','P102','Phòng 102',2),
  ('HINH_THUC_TT','TIEN_MAT','Tiền mặt',1),
  ('HINH_THUC_TT','CHUYEN_KHOAN','Chuyển khoản',2);

INSERT INTO tinh (ma, ten) VALUES ('01','Hà Nội'), ('79','TP. Hồ Chí Minh');
INSERT INTO quan_huyen (tinh_id, ma, ten) VALUES
  (1,'001','Quận Ba Đình'), (1,'002','Quận Hoàn Kiếm'), (2,'760','Quận 1');
INSERT INTO xa_phuong (quan_huyen_id, ma, ten) VALUES
  (1,'00001','Phường Phúc Xá'), (1,'00004','Phường Trúc Bạch'),
  (2,'00037','Phường Hàng Bạc'), (3,'26734','Phường Bến Nghé');
