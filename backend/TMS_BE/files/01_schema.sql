-- =====================================================================
-- 01_schema.sql  —  Tạo toàn bộ bảng cho hệ thống TMS
-- Chạy:  mysql -u tms_user -p tms_db < 01_schema.sql
-- =====================================================================

USE tms_db;

SET FOREIGN_KEY_CHECKS = 0;

-- ---------------------------------------------------------------------
-- Bảng địa giới hành chính (phục vụ cascading dropdown Tỉnh/Huyện/Xã)
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS tinh;
CREATE TABLE tinh (
    id   INT PRIMARY KEY AUTO_INCREMENT,
    ma   VARCHAR(10),
    ten  VARCHAR(200) NOT NULL
) ENGINE=InnoDB;

DROP TABLE IF EXISTS quan_huyen;
CREATE TABLE quan_huyen (
    id      INT PRIMARY KEY AUTO_INCREMENT,
    tinh_id INT NOT NULL,
    ma      VARCHAR(10),
    ten     VARCHAR(200) NOT NULL,
    FOREIGN KEY (tinh_id) REFERENCES tinh(id)
) ENGINE=InnoDB;

DROP TABLE IF EXISTS xa_phuong;
CREATE TABLE xa_phuong (
    id            INT PRIMARY KEY AUTO_INCREMENT,
    quan_huyen_id INT NOT NULL,
    ma            VARCHAR(10),
    ten           VARCHAR(200) NOT NULL,
    FOREIGN KEY (quan_huyen_id) REFERENCES quan_huyen(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- ĐỐI TƯỢNG 1 — danh_muc (danh mục dùng chung)
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS danh_muc;
CREATE TABLE danh_muc (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    loai_dm    VARCHAR(50)  NOT NULL,   -- TRINH_DO, CA_HOC, PHONG_HOC, HINH_THUC_TT...
    ma         VARCHAR(50)  NOT NULL,
    ten        VARCHAR(200) NOT NULL,
    thu_tu     INT DEFAULT 0,
    trang_thai TINYINT DEFAULT 1,       -- 1: hoạt động, 0: ngừng
    UNIQUE KEY uk_danhmuc_loai_ma (loai_dm, ma)  -- chống trùng (loai_dm, ma)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- ĐỐI TƯỢNG 2 — hoc_vien (học viên)
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS hoc_vien;
CREATE TABLE hoc_vien (
    id            INT PRIMARY KEY AUTO_INCREMENT,
    ma_hv         VARCHAR(20) UNIQUE,
    ho_ten        VARCHAR(200) NOT NULL,
    gioi_tinh     TINYINT,               -- 1: Nam, 0: Nữ
    ngay_sinh     DATE,
    email         VARCHAR(200),
    sdt           VARCHAR(15),
    dia_chi       VARCHAR(500),
    xaphuong_id   INT,
    anh_dai_dien  LONGBLOB,              -- ảnh avatar, trả JSON dạng Base64
    nguoi_tao     VARCHAR(100),
    ngay_tao      DATETIME DEFAULT CURRENT_TIMESTAMP,
    nguoi_cap_nhat VARCHAR(100),
    ngay_cap_nhat  DATETIME,
    FOREIGN KEY (xaphuong_id) REFERENCES xa_phuong(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- ĐỐI TƯỢNG 3 — giao_vien (giáo viên)
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS giao_vien;
CREATE TABLE giao_vien (
    id           INT PRIMARY KEY AUTO_INCREMENT,
    ma_gv        VARCHAR(20) UNIQUE,
    ho_ten       VARCHAR(200) NOT NULL,
    chuyen_mon   VARCHAR(200),
    trinh_do     VARCHAR(100),
    so_nam_kn    INT DEFAULT 0,
    trang_thai   TINYINT DEFAULT 1,      -- 1: Đang làm, 0: Nghỉ
    ngay_vao_lam DATE,
    nguoi_tao    VARCHAR(100),
    ngay_tao     DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- ĐỐI TƯỢNG 4 — khoa_hoc (khóa học)
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS khoa_hoc;
CREATE TABLE khoa_hoc (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    ma_kh       VARCHAR(20) UNIQUE,
    ten_kh      VARCHAR(200) NOT NULL,
    trinh_do_id INT,                     -- FK tới danh_muc (loai_dm='TRINH_DO')
    so_buoi     INT,
    hoc_phi     DECIMAL(12,0),           -- tiền: dùng DECIMAL
    mo_ta       LONGTEXT,
    trang_thai  TINYINT DEFAULT 1,
    FOREIGN KEY (trinh_do_id) REFERENCES danh_muc(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- ĐỐI TƯỢNG 5 — lop_hoc + lop_hoc_lich (master–detail)
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS lop_hoc;
CREATE TABLE lop_hoc (
    id              INT PRIMARY KEY AUTO_INCREMENT,
    ma_lop          VARCHAR(20) UNIQUE,
    khoa_hoc_id     INT NOT NULL,
    giao_vien_id    INT,
    phong_hoc_id    INT,                 -- FK tới danh_muc (loai_dm='PHONG_HOC')
    ngay_khai_giang DATE,
    si_so_max       INT DEFAULT 0,
    si_so           INT DEFAULT 0,       -- sĩ số hiện tại (tăng khi đăng ký)
    trang_thai      VARCHAR(20) DEFAULT 'CHUA_HOC',  -- CHUA_HOC, DANG_HOC, KET_THUC
    FOREIGN KEY (khoa_hoc_id) REFERENCES khoa_hoc(id),
    FOREIGN KEY (giao_vien_id) REFERENCES giao_vien(id)
) ENGINE=InnoDB;

DROP TABLE IF EXISTS lop_hoc_lich;
CREATE TABLE lop_hoc_lich (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    lop_hoc_id INT NOT NULL,
    thu        INT,                      -- 2..8 (thứ 2 đến CN)
    ca_hoc_id  INT,                      -- FK tới danh_muc (loai_dm='CA_HOC')
    phong_id   INT,
    FOREIGN KEY (lop_hoc_id) REFERENCES lop_hoc(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- ĐỐI TƯỢNG 6 — dang_ky (đăng ký học)
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS dang_ky;
CREATE TABLE dang_ky (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    hoc_vien_id INT NOT NULL,
    lop_hoc_id  INT NOT NULL,
    ngay_dk     DATETIME DEFAULT CURRENT_TIMESTAMP,
    trang_thai  VARCHAR(20) DEFAULT 'DA_DK',  -- DA_DK, DA_HUY
    UNIQUE KEY uk_dangky_hv_lop (hoc_vien_id, lop_hoc_id),  -- chặn double-enroll
    FOREIGN KEY (hoc_vien_id) REFERENCES hoc_vien(id),
    FOREIGN KEY (lop_hoc_id) REFERENCES lop_hoc(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- ĐỐI TƯỢNG 7 — hoc_phi + phieu_thu
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS hoc_phi;
CREATE TABLE hoc_phi (
    id                INT PRIMARY KEY AUTO_INCREMENT,
    dang_ky_id        INT NOT NULL,
    so_tien_phai_thu  DECIMAL(12,0) NOT NULL DEFAULT 0,
    so_tien_da_thu    DECIMAL(12,0) NOT NULL DEFAULT 0,
    trang_thai        VARCHAR(20) DEFAULT 'CHUA_THU',  -- CHUA_THU, THU_MOT_PHAN, DA_THU_DU
    FOREIGN KEY (dang_ky_id) REFERENCES dang_ky(id)
) ENGINE=InnoDB;

DROP TABLE IF EXISTS phieu_thu;
CREATE TABLE phieu_thu (
    id             INT PRIMARY KEY AUTO_INCREMENT,
    hoc_phi_id     INT NOT NULL,
    so_tien        DECIMAL(12,0) NOT NULL,
    hinh_thuc_tt_id INT,               -- FK tới danh_muc (loai_dm='HINH_THUC_TT')
    ngay_thu       DATETIME DEFAULT CURRENT_TIMESTAMP,
    nguoi_thu      VARCHAR(100),
    FOREIGN KEY (hoc_phi_id) REFERENCES hoc_phi(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- ĐỐI TƯỢNG 8 — diem_danh (điểm danh)
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS diem_danh;
CREATE TABLE diem_danh (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    lop_hoc_id  INT NOT NULL,
    buoi_so     INT NOT NULL,
    hoc_vien_id INT NOT NULL,
    ngay        DATE,
    trang_thai  ENUM('CO_MAT','VANG','TRE') DEFAULT 'CO_MAT',
    ghi_chu     VARCHAR(500),
    UNIQUE KEY uk_diemdanh (lop_hoc_id, buoi_so, hoc_vien_id),  -- cho upsert
    FOREIGN KEY (lop_hoc_id) REFERENCES lop_hoc(id),
    FOREIGN KEY (hoc_vien_id) REFERENCES hoc_vien(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- ĐỐI TƯỢNG 9 — diem_thi (điểm thi / kết quả)
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS diem_thi;
CREATE TABLE diem_thi (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    dang_ky_id INT NOT NULL UNIQUE,
    diem_gk    DECIMAL(4,2),
    diem_ck    DECIMAL(4,2),
    diem_tk    DECIMAL(4,2),            -- tính = gk*0.4 + ck*0.6
    xep_loai   VARCHAR(20),             -- Giỏi/Khá/TB/Yếu
    FOREIGN KEY (dang_ky_id) REFERENCES dang_ky(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- ĐỐI TƯỢNG 10 — chung_chi (chứng chỉ)
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS chung_chi;
CREATE TABLE chung_chi (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    ma_cc      VARCHAR(30) UNIQUE,
    dang_ky_id INT NOT NULL,
    ngay_cap   DATE,
    xep_loai   VARCHAR(20),
    file_pdf   LONGBLOB,                -- file PDF, trả Base64
    nguoi_ky   VARCHAR(100),
    FOREIGN KEY (dang_ky_id) REFERENCES dang_ky(id)
) ENGINE=InnoDB;

SET FOREIGN_KEY_CHECKS = 1;

SELECT 'Đã tạo xong toàn bộ bảng cho TMS' AS ket_qua;
