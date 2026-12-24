-- =====================================================================
-- TMS - STORED PROCEDURES (MySQL 8.x) — nơi chứa TOÀN BỘ NGHIỆP VỤ
-- Convention: sp_<doituong>_<hanhdong>; INPUT p_*, OUTPUT p_out_*/p_total.
-- Báo lỗi nghiệp vụ: SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='MA_LOI: mô tả'
-- (DbContext/AppSqlException sẽ bóc MA_LOI trước dấu ':').
-- Chạy: mysql -u root -p tms_db < 02_procedures.sql
-- =====================================================================
USE tms_db;
SET NAMES utf8mb4;

DELIMITER $$

-- ============================ ĐT1: DANH MỤC ============================
DROP PROCEDURE IF EXISTS sp_danhmuc_list_by_loai $$
CREATE PROCEDURE sp_danhmuc_list_by_loai(IN p_loai_dm VARCHAR(50))
BEGIN
  SELECT id, loai_dm, ma, ten, thu_tu, trang_thai
  FROM danh_muc
  WHERE (p_loai_dm IS NULL OR loai_dm = p_loai_dm)
  ORDER BY thu_tu, id;
END $$

DROP PROCEDURE IF EXISTS sp_danhmuc_get $$
CREATE PROCEDURE sp_danhmuc_get(IN p_id INT)
BEGIN
  SELECT id, loai_dm, ma, ten, thu_tu, trang_thai FROM danh_muc WHERE id = p_id;
END $$

DROP PROCEDURE IF EXISTS sp_danhmuc_create $$
CREATE PROCEDURE sp_danhmuc_create(IN p_loai_dm VARCHAR(50), IN p_ma VARCHAR(50),
    IN p_ten VARCHAR(200), IN p_thu_tu INT)
BEGIN
  IF EXISTS (SELECT 1 FROM danh_muc WHERE loai_dm = p_loai_dm AND ma = p_ma) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_TRUNG_MA: Mã danh mục đã tồn tại trong loại này';
  END IF;
  INSERT INTO danh_muc (loai_dm, ma, ten, thu_tu) VALUES (p_loai_dm, p_ma, p_ten, COALESCE(p_thu_tu,0));
  SELECT LAST_INSERT_ID() AS new_id;
END $$

DROP PROCEDURE IF EXISTS sp_danhmuc_update $$
CREATE PROCEDURE sp_danhmuc_update(IN p_id INT, IN p_loai_dm VARCHAR(50), IN p_ma VARCHAR(50),
    IN p_ten VARCHAR(200), IN p_thu_tu INT, IN p_trang_thai INT)
BEGIN
  IF NOT EXISTS (SELECT 1 FROM danh_muc WHERE id = p_id) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_KHONG_TON_TAI: Danh mục không tồn tại';
  END IF;
  IF EXISTS (SELECT 1 FROM danh_muc WHERE loai_dm = p_loai_dm AND ma = p_ma AND id <> p_id) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_TRUNG_MA: Mã danh mục đã tồn tại trong loại này';
  END IF;
  UPDATE danh_muc SET loai_dm = p_loai_dm, ma = p_ma, ten = p_ten,
    thu_tu = COALESCE(p_thu_tu, thu_tu), trang_thai = COALESCE(p_trang_thai, trang_thai)
  WHERE id = p_id;
  SELECT p_id AS id;
END $$

DROP PROCEDURE IF EXISTS sp_danhmuc_delete $$
CREATE PROCEDURE sp_danhmuc_delete(IN p_id INT)
BEGIN
  DECLARE v_loai VARCHAR(50);
  SELECT loai_dm INTO v_loai FROM danh_muc WHERE id = p_id;
  IF v_loai IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_KHONG_TON_TAI: Danh mục không tồn tại';
  END IF;
  -- Chặn xoá khi đang được tham chiếu
  IF v_loai = 'TRINH_DO' AND (EXISTS (SELECT 1 FROM khoa_hoc WHERE trinh_do_id = p_id)
        OR EXISTS (SELECT 1 FROM giao_vien WHERE trinh_do_id = p_id)) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_DANG_DUNG: Danh mục đang được tham chiếu, không thể xoá';
  END IF;
  IF v_loai = 'CA_HOC' AND EXISTS (SELECT 1 FROM lop_hoc_lich WHERE ca_hoc_id = p_id) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_DANG_DUNG: Ca học đang được dùng trong lịch lớp';
  END IF;
  DELETE FROM danh_muc WHERE id = p_id;
  SELECT p_id AS id;
END $$

-- ============================ ĐT2: HỌC VIÊN ============================
DROP PROCEDURE IF EXISTS sp_hocvien_search $$
CREATE PROCEDURE sp_hocvien_search(IN p_ho_ten VARCHAR(200), IN p_sdt VARCHAR(20), IN p_gioi_tinh INT,
    IN p_ngay_sinh_min VARCHAR(10), IN p_ngay_sinh_max VARCHAR(10),
    IN p_tinh_id INT, IN p_quan_huyen_id INT, IN p_xa_phuong_id INT,
    IN p_page INT, IN p_size INT, OUT p_total BIGINT)
BEGIN
  DECLARE v_offset INT;
  IF p_page IS NULL OR p_page < 1 THEN SET p_page = 1; END IF;
  IF p_size IS NULL OR p_size < 1 THEN SET p_size = 20; END IF;
  SET v_offset = (p_page - 1) * p_size;

  SELECT COUNT(*) INTO p_total
  FROM hoc_vien hv
  LEFT JOIN xa_phuong xp ON xp.id = hv.xaphuong_id
  LEFT JOIN quan_huyen qh ON qh.id = xp.quan_huyen_id
  WHERE (p_ho_ten IS NULL OR p_ho_ten = '' OR hv.ho_ten LIKE CONCAT('%', p_ho_ten, '%'))
    AND (p_sdt IS NULL OR p_sdt = '' OR hv.sdt LIKE CONCAT('%', p_sdt, '%'))
    AND (p_gioi_tinh IS NULL OR hv.gioi_tinh = p_gioi_tinh)
    AND (p_ngay_sinh_min IS NULL OR p_ngay_sinh_min = '' OR hv.ngay_sinh >= p_ngay_sinh_min)
    AND (p_ngay_sinh_max IS NULL OR p_ngay_sinh_max = '' OR hv.ngay_sinh <= p_ngay_sinh_max)
    AND (p_xa_phuong_id IS NULL OR hv.xaphuong_id = p_xa_phuong_id)
    AND (p_quan_huyen_id IS NULL OR qh.id = p_quan_huyen_id)
    AND (p_tinh_id IS NULL OR qh.tinh_id = p_tinh_id);

  SELECT hv.id, hv.ma_hv, hv.ho_ten, hv.gioi_tinh, hv.ngay_sinh, hv.email, hv.sdt,
         hv.dia_chi, hv.xaphuong_id, xp.ten AS xa_phuong_ten, hv.anh_url, hv.ngay_tao
  FROM hoc_vien hv
  LEFT JOIN xa_phuong xp ON xp.id = hv.xaphuong_id
  LEFT JOIN quan_huyen qh ON qh.id = xp.quan_huyen_id
  WHERE (p_ho_ten IS NULL OR p_ho_ten = '' OR hv.ho_ten LIKE CONCAT('%', p_ho_ten, '%'))
    AND (p_sdt IS NULL OR p_sdt = '' OR hv.sdt LIKE CONCAT('%', p_sdt, '%'))
    AND (p_gioi_tinh IS NULL OR hv.gioi_tinh = p_gioi_tinh)
    AND (p_ngay_sinh_min IS NULL OR p_ngay_sinh_min = '' OR hv.ngay_sinh >= p_ngay_sinh_min)
    AND (p_ngay_sinh_max IS NULL OR p_ngay_sinh_max = '' OR hv.ngay_sinh <= p_ngay_sinh_max)
    AND (p_xa_phuong_id IS NULL OR hv.xaphuong_id = p_xa_phuong_id)
    AND (p_quan_huyen_id IS NULL OR qh.id = p_quan_huyen_id)
    AND (p_tinh_id IS NULL OR qh.tinh_id = p_tinh_id)
  ORDER BY hv.id DESC
  LIMIT v_offset, p_size;
END $$

DROP PROCEDURE IF EXISTS sp_hocvien_get $$
CREATE PROCEDURE sp_hocvien_get(IN p_id INT)
BEGIN
  SELECT hv.*, xp.ten AS xa_phuong_ten FROM hoc_vien hv
  LEFT JOIN xa_phuong xp ON xp.id = hv.xaphuong_id WHERE hv.id = p_id;
END $$

DROP PROCEDURE IF EXISTS sp_hocvien_create $$
CREATE PROCEDURE sp_hocvien_create(IN p_ma_hv VARCHAR(50), IN p_ho_ten VARCHAR(200), IN p_gioi_tinh INT,
    IN p_ngay_sinh VARCHAR(10), IN p_email VARCHAR(150), IN p_sdt VARCHAR(20),
    IN p_dia_chi VARCHAR(300), IN p_xaphuong_id INT, IN p_nguoi_tao VARCHAR(100))
BEGIN
  IF p_ma_hv IS NOT NULL AND p_ma_hv <> '' AND EXISTS (SELECT 1 FROM hoc_vien WHERE ma_hv = p_ma_hv) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_TRUNG_MA: Mã học viên đã tồn tại';
  END IF;
  INSERT INTO hoc_vien (ma_hv, ho_ten, gioi_tinh, ngay_sinh, email, sdt, dia_chi, xaphuong_id, nguoi_tao)
  VALUES (p_ma_hv, p_ho_ten, p_gioi_tinh, NULLIF(p_ngay_sinh,''), p_email, p_sdt, p_dia_chi, p_xaphuong_id, p_nguoi_tao);
  UPDATE hoc_vien SET ma_hv = CONCAT('HV', LPAD(id,6,'0')) WHERE id = LAST_INSERT_ID() AND (ma_hv IS NULL OR ma_hv = '');
  SELECT LAST_INSERT_ID() AS new_id;
END $$

DROP PROCEDURE IF EXISTS sp_hocvien_update $$
CREATE PROCEDURE sp_hocvien_update(IN p_id INT, IN p_ho_ten VARCHAR(200), IN p_gioi_tinh INT,
    IN p_ngay_sinh VARCHAR(10), IN p_email VARCHAR(150), IN p_sdt VARCHAR(20),
    IN p_dia_chi VARCHAR(300), IN p_xaphuong_id INT)
BEGIN
  IF NOT EXISTS (SELECT 1 FROM hoc_vien WHERE id = p_id) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_KHONG_TON_TAI: Học viên không tồn tại';
  END IF;
  UPDATE hoc_vien SET ho_ten = p_ho_ten, gioi_tinh = p_gioi_tinh, ngay_sinh = NULLIF(p_ngay_sinh,''),
    email = p_email, sdt = p_sdt, dia_chi = p_dia_chi, xaphuong_id = p_xaphuong_id
  WHERE id = p_id;
  SELECT p_id AS id;
END $$

DROP PROCEDURE IF EXISTS sp_hocvien_delete $$
CREATE PROCEDURE sp_hocvien_delete(IN p_id INT)
BEGIN
  IF EXISTS (SELECT 1 FROM dang_ky WHERE hoc_vien_id = p_id) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_DANG_DUNG: Học viên đã có đăng ký học, không thể xoá';
  END IF;
  DELETE FROM hoc_vien WHERE id = p_id;
  SELECT p_id AS id;
END $$

DROP PROCEDURE IF EXISTS sp_hocvien_import_batch $$
CREATE PROCEDURE sp_hocvien_import_batch(IN p_json LONGTEXT, IN p_nguoi_tao VARCHAR(100), OUT p_so_dong INT)
BEGIN
  INSERT INTO hoc_vien (ma_hv, ho_ten, gioi_tinh, ngay_sinh, email, sdt, dia_chi, xaphuong_id, nguoi_tao)
  SELECT NULLIF(jt.ma_hv,''), jt.ho_ten, jt.gioi_tinh, NULLIF(jt.ngay_sinh,''), jt.email, jt.sdt,
         jt.dia_chi, jt.xaphuong_id, p_nguoi_tao
  FROM JSON_TABLE(COALESCE(p_json,'[]'), '$[*]' COLUMNS (
         ma_hv       VARCHAR(50)  PATH '$.maHv',
         ho_ten      VARCHAR(200) PATH '$.hoTen',
         gioi_tinh   INT          PATH '$.gioiTinh',
         ngay_sinh   VARCHAR(10)  PATH '$.ngaySinh',
         email       VARCHAR(150) PATH '$.email',
         sdt         VARCHAR(20)  PATH '$.sdt',
         dia_chi     VARCHAR(300) PATH '$.diaChi',
         xaphuong_id INT          PATH '$.xaphuongId'
       )) jt
  WHERE jt.ho_ten IS NOT NULL AND jt.ho_ten <> '';
  SET p_so_dong = ROW_COUNT();
  UPDATE hoc_vien SET ma_hv = CONCAT('HV', LPAD(id,6,'0')) WHERE ma_hv IS NULL OR ma_hv = '';
END $$

DROP PROCEDURE IF EXISTS sp_hocvien_set_avatar $$
CREATE PROCEDURE sp_hocvien_set_avatar(IN p_id INT, IN p_anh_url VARCHAR(500))
BEGIN
  IF NOT EXISTS (SELECT 1 FROM hoc_vien WHERE id = p_id) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_KHONG_TON_TAI: Học viên không tồn tại';
  END IF;
  UPDATE hoc_vien SET anh_url = p_anh_url WHERE id = p_id;
  SELECT p_id AS id, p_anh_url AS anh_url;
END $$

DROP PROCEDURE IF EXISTS sp_diachi_tinh $$
CREATE PROCEDURE sp_diachi_tinh()
BEGIN
  SELECT id, ma, ten FROM tinh ORDER BY ten;
END $$

DROP PROCEDURE IF EXISTS sp_diachi_quanhuyen $$
CREATE PROCEDURE sp_diachi_quanhuyen(IN p_tinh_id INT)
BEGIN
  SELECT id, tinh_id, ma, ten FROM quan_huyen WHERE p_tinh_id IS NULL OR tinh_id = p_tinh_id ORDER BY ten;
END $$

DROP PROCEDURE IF EXISTS sp_diachi_xaphuong $$
CREATE PROCEDURE sp_diachi_xaphuong(IN p_quanhuyen_id INT)
BEGIN
  SELECT id, quan_huyen_id, ma, ten FROM xa_phuong WHERE p_quanhuyen_id IS NULL OR quan_huyen_id = p_quanhuyen_id ORDER BY ten;
END $$

-- ============================ ĐT3: GIÁO VIÊN ============================
DROP PROCEDURE IF EXISTS sp_giaovien_list $$
CREATE PROCEDURE sp_giaovien_list(IN p_ho_ten VARCHAR(200), IN p_trang_thai INT)
BEGIN
  SELECT gv.*, dm.ten AS trinh_do_ten FROM giao_vien gv
  LEFT JOIN danh_muc dm ON dm.id = gv.trinh_do_id
  WHERE (p_ho_ten IS NULL OR p_ho_ten = '' OR gv.ho_ten LIKE CONCAT('%', p_ho_ten, '%'))
    AND (p_trang_thai IS NULL OR gv.trang_thai = p_trang_thai)
  ORDER BY gv.id DESC;
END $$

DROP PROCEDURE IF EXISTS sp_giaovien_get $$
CREATE PROCEDURE sp_giaovien_get(IN p_id INT)
BEGIN
  SELECT * FROM giao_vien WHERE id = p_id;
END $$

DROP PROCEDURE IF EXISTS sp_giaovien_create $$
CREATE PROCEDURE sp_giaovien_create(IN p_ma_gv VARCHAR(50), IN p_ho_ten VARCHAR(200), IN p_chuyen_mon VARCHAR(200),
    IN p_trinh_do_id INT, IN p_so_nam_kn INT, IN p_ngay_vao_lam VARCHAR(10))
BEGIN
  IF p_ma_gv IS NOT NULL AND p_ma_gv <> '' AND EXISTS (SELECT 1 FROM giao_vien WHERE ma_gv = p_ma_gv) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_TRUNG_MA: Mã giáo viên đã tồn tại';
  END IF;
  INSERT INTO giao_vien (ma_gv, ho_ten, chuyen_mon, trinh_do_id, so_nam_kn, trang_thai, ngay_vao_lam)
  VALUES (p_ma_gv, p_ho_ten, p_chuyen_mon, p_trinh_do_id, COALESCE(p_so_nam_kn,0), 1, NULLIF(p_ngay_vao_lam,''));
  UPDATE giao_vien SET ma_gv = CONCAT('GV', LPAD(id,4,'0')) WHERE id = LAST_INSERT_ID() AND (ma_gv IS NULL OR ma_gv = '');
  SELECT LAST_INSERT_ID() AS new_id;
END $$

DROP PROCEDURE IF EXISTS sp_giaovien_update $$
CREATE PROCEDURE sp_giaovien_update(IN p_id INT, IN p_ho_ten VARCHAR(200), IN p_chuyen_mon VARCHAR(200),
    IN p_trinh_do_id INT, IN p_so_nam_kn INT, IN p_ngay_vao_lam VARCHAR(10))
BEGIN
  IF NOT EXISTS (SELECT 1 FROM giao_vien WHERE id = p_id) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_KHONG_TON_TAI: Giáo viên không tồn tại';
  END IF;
  UPDATE giao_vien SET ho_ten = p_ho_ten, chuyen_mon = p_chuyen_mon, trinh_do_id = p_trinh_do_id,
    so_nam_kn = COALESCE(p_so_nam_kn, so_nam_kn), ngay_vao_lam = NULLIF(p_ngay_vao_lam,'')
  WHERE id = p_id;
  SELECT p_id AS id;
END $$

DROP PROCEDURE IF EXISTS sp_giaovien_doi_trangthai $$
CREATE PROCEDURE sp_giaovien_doi_trangthai(IN p_id INT, IN p_trang_thai INT, IN p_ly_do VARCHAR(300))
BEGIN
  IF NOT EXISTS (SELECT 1 FROM giao_vien WHERE id = p_id) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_KHONG_TON_TAI: Giáo viên không tồn tại';
  END IF;
  -- Ràng buộc nghiệp vụ: không cho Nghỉ (0) khi còn lớp đang hoạt động
  IF p_trang_thai = 0 AND EXISTS (
        SELECT 1 FROM lop_hoc WHERE giao_vien_id = p_id AND trang_thai IN ('MO_DK','DANG_HOC')) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_CON_LOP: Giáo viên còn lớp đang hoạt động, không thể chuyển Nghỉ';
  END IF;
  UPDATE giao_vien SET trang_thai = p_trang_thai WHERE id = p_id;
  SELECT p_id AS id, p_trang_thai AS trang_thai;
END $$

-- ============================ ĐT4: KHÓA HỌC ============================
DROP PROCEDURE IF EXISTS sp_khoahoc_list $$
CREATE PROCEDURE sp_khoahoc_list(IN p_ten_kh VARCHAR(200), IN p_trinh_do_id INT, IN p_trang_thai INT)
BEGIN
  SELECT id, ma_kh, ten_kh, trinh_do_id, so_buoi, hoc_phi, mo_ta, trang_thai FROM khoa_hoc
  WHERE (p_ten_kh IS NULL OR p_ten_kh = '' OR ten_kh LIKE CONCAT('%', p_ten_kh, '%'))
    AND (p_trinh_do_id IS NULL OR trinh_do_id = p_trinh_do_id)
    AND (p_trang_thai IS NULL OR trang_thai = p_trang_thai)
  ORDER BY id DESC;
END $$

DROP PROCEDURE IF EXISTS sp_khoahoc_get $$
CREATE PROCEDURE sp_khoahoc_get(IN p_id INT)
BEGIN
  SELECT id, ma_kh, ten_kh, trinh_do_id, so_buoi, hoc_phi, mo_ta, trang_thai FROM khoa_hoc WHERE id = p_id;
END $$

DROP PROCEDURE IF EXISTS sp_khoahoc_create $$
CREATE PROCEDURE sp_khoahoc_create(IN p_ten_kh VARCHAR(200), IN p_trinh_do_id INT, IN p_so_buoi INT,
    IN p_hoc_phi DECIMAL(12,0), IN p_mo_ta LONGTEXT)
BEGIN
  INSERT INTO khoa_hoc (ten_kh, trinh_do_id, so_buoi, hoc_phi, mo_ta, trang_thai)
  VALUES (p_ten_kh, p_trinh_do_id, p_so_buoi, COALESCE(p_hoc_phi,0), p_mo_ta, 1);
  UPDATE khoa_hoc SET ma_kh = CONCAT('KH', LPAD(id,4,'0')) WHERE id = LAST_INSERT_ID();
  SELECT LAST_INSERT_ID() AS new_id;
END $$

DROP PROCEDURE IF EXISTS sp_khoahoc_update $$
CREATE PROCEDURE sp_khoahoc_update(IN p_id INT, IN p_ten_kh VARCHAR(200), IN p_trinh_do_id INT,
    IN p_so_buoi INT, IN p_hoc_phi DECIMAL(12,0), IN p_mo_ta LONGTEXT)
BEGIN
  IF NOT EXISTS (SELECT 1 FROM khoa_hoc WHERE id = p_id) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_KHONG_TON_TAI: Khóa học không tồn tại';
  END IF;
  UPDATE khoa_hoc SET ten_kh = p_ten_kh, trinh_do_id = p_trinh_do_id, so_buoi = p_so_buoi,
    hoc_phi = COALESCE(p_hoc_phi, hoc_phi), mo_ta = p_mo_ta WHERE id = p_id;
  SELECT p_id AS id;
END $$

DROP PROCEDURE IF EXISTS sp_khoahoc_delete $$
CREATE PROCEDURE sp_khoahoc_delete(IN p_id INT)
BEGIN
  IF EXISTS (SELECT 1 FROM lop_hoc WHERE khoa_hoc_id = p_id) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_DANG_DUNG: Khóa học đã có lớp, không thể xoá';
  END IF;
  DELETE FROM khoa_hoc WHERE id = p_id;
  SELECT p_id AS id;
END $$

-- ============================ ĐT5: LỚP HỌC ============================
DROP PROCEDURE IF EXISTS sp_lophoc_list $$
CREATE PROCEDURE sp_lophoc_list(IN p_ma_lop VARCHAR(50), IN p_khoa_hoc_id INT, IN p_giao_vien_id INT,
    IN p_trang_thai VARCHAR(20), IN p_page INT, IN p_size INT, OUT p_total BIGINT)
BEGIN
  DECLARE v_offset INT;
  IF p_page IS NULL OR p_page < 1 THEN SET p_page = 1; END IF;
  IF p_size IS NULL OR p_size < 1 THEN SET p_size = 20; END IF;
  SET v_offset = (p_page - 1) * p_size;

  SELECT COUNT(*) INTO p_total FROM lop_hoc lh
  WHERE (p_ma_lop IS NULL OR p_ma_lop = '' OR lh.ma_lop LIKE CONCAT('%', p_ma_lop, '%'))
    AND (p_khoa_hoc_id IS NULL OR lh.khoa_hoc_id = p_khoa_hoc_id)
    AND (p_giao_vien_id IS NULL OR lh.giao_vien_id = p_giao_vien_id)
    AND (p_trang_thai IS NULL OR p_trang_thai = '' OR lh.trang_thai = p_trang_thai);

  SELECT lh.id, lh.ma_lop, lh.khoa_hoc_id, kh.ten_kh, lh.giao_vien_id, gv.ho_ten AS giao_vien_ten,
         lh.phong_hoc_id, lh.ngay_khai_giang, lh.si_so_max, lh.si_so, lh.trang_thai
  FROM lop_hoc lh
  LEFT JOIN khoa_hoc kh ON kh.id = lh.khoa_hoc_id
  LEFT JOIN giao_vien gv ON gv.id = lh.giao_vien_id
  WHERE (p_ma_lop IS NULL OR p_ma_lop = '' OR lh.ma_lop LIKE CONCAT('%', p_ma_lop, '%'))
    AND (p_khoa_hoc_id IS NULL OR lh.khoa_hoc_id = p_khoa_hoc_id)
    AND (p_giao_vien_id IS NULL OR lh.giao_vien_id = p_giao_vien_id)
    AND (p_trang_thai IS NULL OR p_trang_thai = '' OR lh.trang_thai = p_trang_thai)
  ORDER BY lh.id DESC
  LIMIT v_offset, p_size;
END $$

DROP PROCEDURE IF EXISTS sp_lophoc_get_detail $$
CREATE PROCEDURE sp_lophoc_get_detail(IN p_id INT)
BEGIN
  -- Result set 1: thông tin lớp
  SELECT lh.id, lh.ma_lop, lh.khoa_hoc_id, kh.ten_kh, lh.giao_vien_id, gv.ho_ten AS giao_vien_ten,
         lh.phong_hoc_id, lh.ngay_khai_giang, lh.si_so_max, lh.si_so, lh.trang_thai
  FROM lop_hoc lh
  LEFT JOIN khoa_hoc kh ON kh.id = lh.khoa_hoc_id
  LEFT JOIN giao_vien gv ON gv.id = lh.giao_vien_id
  WHERE lh.id = p_id;
  -- Result set 2: lịch học
  SELECT l.id, l.lop_hoc_id, l.thu, l.ca_hoc_id, ca.ten AS ca_hoc_ten, l.phong_id
  FROM lop_hoc_lich l
  LEFT JOIN danh_muc ca ON ca.id = l.ca_hoc_id
  WHERE l.lop_hoc_id = p_id
  ORDER BY l.thu;
END $$

DROP PROCEDURE IF EXISTS sp_lophoc_create $$
CREATE PROCEDURE sp_lophoc_create(IN p_ma_lop VARCHAR(50), IN p_khoa_hoc_id INT, IN p_giao_vien_id INT,
    IN p_phong_hoc_id INT, IN p_ngay_khai_giang VARCHAR(10), IN p_si_so_max INT, IN p_lich_json LONGTEXT)
BEGIN
  DECLARE v_new_id INT;
  DECLARE EXIT HANDLER FOR SQLEXCEPTION BEGIN ROLLBACK; RESIGNAL; END;
  START TRANSACTION;
    INSERT INTO lop_hoc (ma_lop, khoa_hoc_id, giao_vien_id, phong_hoc_id, ngay_khai_giang, si_so_max, si_so, trang_thai)
    VALUES (p_ma_lop, p_khoa_hoc_id, p_giao_vien_id, p_phong_hoc_id, NULLIF(p_ngay_khai_giang,''), COALESCE(p_si_so_max,0), 0, 'MO_DK');
    SET v_new_id = LAST_INSERT_ID();
    UPDATE lop_hoc SET ma_lop = CONCAT('L', LPAD(v_new_id,4,'0')) WHERE id = v_new_id AND (ma_lop IS NULL OR ma_lop = '');
    -- Parse mảng lịch học bằng JSON_TABLE
    INSERT INTO lop_hoc_lich (lop_hoc_id, thu, ca_hoc_id, phong_id)
    SELECT v_new_id, jt.thu, jt.ca_hoc_id, jt.phong_id
    FROM JSON_TABLE(COALESCE(p_lich_json,'[]'), '$[*]' COLUMNS (
           thu       INT PATH '$.thu',
           ca_hoc_id INT PATH '$.caHocId',
           phong_id  INT PATH '$.phongId'
         )) jt;
  COMMIT;
  SELECT v_new_id AS new_id;
END $$

DROP PROCEDURE IF EXISTS sp_lophoc_update $$
CREATE PROCEDURE sp_lophoc_update(IN p_id INT, IN p_giao_vien_id INT, IN p_phong_hoc_id INT,
    IN p_ngay_khai_giang VARCHAR(10), IN p_si_so_max INT, IN p_trang_thai VARCHAR(20), IN p_lich_json LONGTEXT)
BEGIN
  DECLARE EXIT HANDLER FOR SQLEXCEPTION BEGIN ROLLBACK; RESIGNAL; END;
  IF NOT EXISTS (SELECT 1 FROM lop_hoc WHERE id = p_id) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_KHONG_TON_TAI: Lớp học không tồn tại';
  END IF;
  START TRANSACTION;
    UPDATE lop_hoc SET giao_vien_id = p_giao_vien_id, phong_hoc_id = p_phong_hoc_id,
      ngay_khai_giang = NULLIF(p_ngay_khai_giang,''), si_so_max = COALESCE(p_si_so_max, si_so_max),
      trang_thai = COALESCE(NULLIF(p_trang_thai,''), trang_thai)
    WHERE id = p_id;
    IF p_lich_json IS NOT NULL AND p_lich_json <> '' AND JSON_LENGTH(p_lich_json) >= 0 THEN
      DELETE FROM lop_hoc_lich WHERE lop_hoc_id = p_id;
      INSERT INTO lop_hoc_lich (lop_hoc_id, thu, ca_hoc_id, phong_id)
      SELECT p_id, jt.thu, jt.ca_hoc_id, jt.phong_id
      FROM JSON_TABLE(p_lich_json, '$[*]' COLUMNS (
             thu INT PATH '$.thu', ca_hoc_id INT PATH '$.caHocId', phong_id INT PATH '$.phongId')) jt;
    END IF;
  COMMIT;
  SELECT p_id AS id;
END $$

-- ============================ ĐT6: ĐĂNG KÝ HỌC ============================
DROP PROCEDURE IF EXISTS sp_dangky_enroll $$
CREATE PROCEDURE sp_dangky_enroll(IN p_hoc_vien_id INT, IN p_lop_hoc_id INT, IN p_nguoi_tao VARCHAR(100),
    OUT p_dang_ky_id INT, OUT p_hoc_phi_id INT)
BEGIN
  DECLARE v_si_so INT; DECLARE v_si_so_max INT; DECLARE v_khoa_hoc_id INT; DECLARE v_hoc_phi DECIMAL(14,2);
  DECLARE EXIT HANDLER FOR SQLEXCEPTION BEGIN ROLLBACK; RESIGNAL; END;
  START TRANSACTION;
    SELECT si_so, si_so_max, khoa_hoc_id INTO v_si_so, v_si_so_max, v_khoa_hoc_id
    FROM lop_hoc WHERE id = p_lop_hoc_id FOR UPDATE;
    IF v_khoa_hoc_id IS NULL THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_LOP_KHONG_TON_TAI: Lớp học không tồn tại';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM hoc_vien WHERE id = p_hoc_vien_id) THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_HV_KHONG_TON_TAI: Học viên không tồn tại';
    END IF;
    IF v_si_so_max > 0 AND v_si_so >= v_si_so_max THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_DU_SI_SO: Lớp đã đủ sĩ số';
    END IF;
    IF EXISTS (SELECT 1 FROM dang_ky WHERE hoc_vien_id = p_hoc_vien_id AND lop_hoc_id = p_lop_hoc_id AND trang_thai <> 'HUY') THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_DA_DANG_KY: Học viên đã đăng ký lớp này';
    END IF;
    INSERT INTO dang_ky (hoc_vien_id, lop_hoc_id, nguoi_tao) VALUES (p_hoc_vien_id, p_lop_hoc_id, p_nguoi_tao);
    SET p_dang_ky_id = LAST_INSERT_ID();
    SELECT hoc_phi INTO v_hoc_phi FROM khoa_hoc WHERE id = v_khoa_hoc_id;
    INSERT INTO hoc_phi (dang_ky_id, so_tien_phai_thu, so_tien_da_thu, trang_thai)
    VALUES (p_dang_ky_id, COALESCE(v_hoc_phi,0), 0, 'CHUA_THU');
    SET p_hoc_phi_id = LAST_INSERT_ID();
    UPDATE lop_hoc SET si_so = si_so + 1 WHERE id = p_lop_hoc_id;
  COMMIT;
  SELECT p_dang_ky_id AS dang_ky_id, p_hoc_phi_id AS hoc_phi_id;
END $$

DROP PROCEDURE IF EXISTS sp_dangky_huy $$
CREATE PROCEDURE sp_dangky_huy(IN p_id INT)
BEGIN
  DECLARE v_lop_hoc_id INT; DECLARE v_trang_thai VARCHAR(20); DECLARE v_da_thu DECIMAL(14,2);
  DECLARE EXIT HANDLER FOR SQLEXCEPTION BEGIN ROLLBACK; RESIGNAL; END;
  START TRANSACTION;
    SELECT lop_hoc_id, trang_thai INTO v_lop_hoc_id, v_trang_thai FROM dang_ky WHERE id = p_id FOR UPDATE;
    IF v_lop_hoc_id IS NULL THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_KHONG_TON_TAI: Đăng ký không tồn tại';
    END IF;
    IF v_trang_thai = 'HUY' THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_DA_HUY: Đăng ký đã bị huỷ trước đó';
    END IF;
    SELECT COALESCE(SUM(so_tien_da_thu),0) INTO v_da_thu FROM hoc_phi WHERE dang_ky_id = p_id;
    IF v_da_thu > 0 THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_DA_THANH_TOAN: Đăng ký đã phát sinh thanh toán, không thể huỷ';
    END IF;
    UPDATE dang_ky SET trang_thai = 'HUY' WHERE id = p_id;
    UPDATE lop_hoc SET si_so = GREATEST(si_so - 1, 0) WHERE id = v_lop_hoc_id;
  COMMIT;
  SELECT p_id AS id;
END $$

DROP PROCEDURE IF EXISTS sp_dangky_search $$
CREATE PROCEDURE sp_dangky_search(IN p_hoc_vien_id INT, IN p_lop_hoc_id INT, IN p_trang_thai VARCHAR(20),
    IN p_page INT, IN p_size INT, OUT p_total BIGINT)
BEGIN
  DECLARE v_offset INT;
  IF p_page IS NULL OR p_page < 1 THEN SET p_page = 1; END IF;
  IF p_size IS NULL OR p_size < 1 THEN SET p_size = 20; END IF;
  SET v_offset = (p_page - 1) * p_size;

  SELECT COUNT(*) INTO p_total FROM dang_ky dk
  WHERE (p_hoc_vien_id IS NULL OR dk.hoc_vien_id = p_hoc_vien_id)
    AND (p_lop_hoc_id IS NULL OR dk.lop_hoc_id = p_lop_hoc_id)
    AND (p_trang_thai IS NULL OR p_trang_thai = '' OR dk.trang_thai = p_trang_thai);

  SELECT dk.id, dk.hoc_vien_id, hv.ho_ten AS hoc_vien_ten, dk.lop_hoc_id, lh.ma_lop,
         dk.ngay_dk, dk.trang_thai, dk.nguoi_tao,
         hp.so_tien_phai_thu, hp.so_tien_da_thu, hp.trang_thai AS hoc_phi_trang_thai
  FROM dang_ky dk
  LEFT JOIN hoc_vien hv ON hv.id = dk.hoc_vien_id
  LEFT JOIN lop_hoc lh ON lh.id = dk.lop_hoc_id
  LEFT JOIN hoc_phi hp ON hp.dang_ky_id = dk.id
  WHERE (p_hoc_vien_id IS NULL OR dk.hoc_vien_id = p_hoc_vien_id)
    AND (p_lop_hoc_id IS NULL OR dk.lop_hoc_id = p_lop_hoc_id)
    AND (p_trang_thai IS NULL OR p_trang_thai = '' OR dk.trang_thai = p_trang_thai)
  ORDER BY dk.id DESC
  LIMIT v_offset, p_size;
END $$

-- ============================ ĐT7: HỌC PHÍ ============================
DROP PROCEDURE IF EXISTS sp_hocphi_thanh_toan $$
CREATE PROCEDURE sp_hocphi_thanh_toan(IN p_hoc_phi_id INT, IN p_so_tien DECIMAL(14,2),
    IN p_hinh_thuc_tt INT, IN p_nguoi_thu VARCHAR(100))
BEGIN
  DECLARE v_phai DECIMAL(14,2); DECLARE v_da DECIMAL(14,2); DECLARE v_moi DECIMAL(14,2);
  DECLARE EXIT HANDLER FOR SQLEXCEPTION BEGIN ROLLBACK; RESIGNAL; END;
  START TRANSACTION;
    SELECT so_tien_phai_thu, so_tien_da_thu INTO v_phai, v_da FROM hoc_phi WHERE id = p_hoc_phi_id FOR UPDATE;
    IF v_phai IS NULL THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_KHONG_TON_TAI: Bản ghi học phí không tồn tại';
    END IF;
    IF p_so_tien IS NULL OR p_so_tien <= 0 THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_SO_TIEN: Số tiền thu phải lớn hơn 0';
    END IF;
    SET v_moi = v_da + p_so_tien;
    IF v_moi > v_phai THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_VUOT_CONG_NO: Số tiền thu vượt quá công nợ còn lại';
    END IF;
    INSERT INTO phieu_thu (hoc_phi_id, so_tien, hinh_thuc_tt_id, nguoi_thu)
    VALUES (p_hoc_phi_id, p_so_tien, p_hinh_thuc_tt, p_nguoi_thu);
    UPDATE hoc_phi SET so_tien_da_thu = v_moi,
      trang_thai = CASE WHEN v_moi >= v_phai THEN 'DA_THU_DU' WHEN v_moi > 0 THEN 'THU_MOT_PHAN' ELSE 'CHUA_THU' END
    WHERE id = p_hoc_phi_id;
  COMMIT;
  SELECT p_hoc_phi_id AS hoc_phi_id, v_moi AS so_tien_da_thu, (v_phai - v_moi) AS con_lai;
END $$

DROP PROCEDURE IF EXISTS sp_hocphi_congno_hocvien $$
CREATE PROCEDURE sp_hocphi_congno_hocvien(IN p_hoc_vien_id INT)
BEGIN
  SELECT dk.id AS dang_ky_id, lh.ma_lop, kh.ten_kh,
         hp.id AS hoc_phi_id, hp.so_tien_phai_thu, hp.so_tien_da_thu,
         (hp.so_tien_phai_thu - hp.so_tien_da_thu) AS con_no, hp.trang_thai
  FROM dang_ky dk
  JOIN hoc_phi hp ON hp.dang_ky_id = dk.id
  JOIN lop_hoc lh ON lh.id = dk.lop_hoc_id
  JOIN khoa_hoc kh ON kh.id = lh.khoa_hoc_id
  WHERE dk.hoc_vien_id = p_hoc_vien_id AND dk.trang_thai <> 'HUY'
  ORDER BY dk.id DESC;
END $$

DROP PROCEDURE IF EXISTS sp_doanhthu_thongke $$
CREATE PROCEDURE sp_doanhthu_thongke(IN p_tu_ngay VARCHAR(10), IN p_den_ngay VARCHAR(10), IN p_khoa_hoc_id INT)
BEGIN
  SELECT DATE_FORMAT(pt.ngay_thu, '%Y-%m') AS thang,
         COUNT(*) AS so_phieu,
         SUM(pt.so_tien) AS doanh_thu
  FROM phieu_thu pt
  JOIN hoc_phi hp ON hp.id = pt.hoc_phi_id
  JOIN dang_ky dk ON dk.id = hp.dang_ky_id
  JOIN lop_hoc lh ON lh.id = dk.lop_hoc_id
  WHERE (p_tu_ngay IS NULL OR p_tu_ngay = '' OR pt.ngay_thu >= p_tu_ngay)
    AND (p_den_ngay IS NULL OR p_den_ngay = '' OR pt.ngay_thu <= CONCAT(p_den_ngay, ' 23:59:59'))
    AND (p_khoa_hoc_id IS NULL OR lh.khoa_hoc_id = p_khoa_hoc_id)
  GROUP BY DATE_FORMAT(pt.ngay_thu, '%Y-%m')
  ORDER BY thang;
END $$

-- ============================ ĐT8: ĐIỂM DANH ============================
DROP PROCEDURE IF EXISTS sp_diemdanh_batch $$
CREATE PROCEDURE sp_diemdanh_batch(IN p_lop_hoc_id INT, IN p_buoi_so INT, IN p_ngay VARCHAR(10), IN p_json LONGTEXT)
BEGIN
  DECLARE v_so INT;
  INSERT INTO diem_danh (lop_hoc_id, buoi_so, hoc_vien_id, ngay, trang_thai, ghi_chu)
  SELECT p_lop_hoc_id, p_buoi_so, jt.hoc_vien_id, NULLIF(p_ngay,''), jt.trang_thai, jt.ghi_chu
  FROM JSON_TABLE(COALESCE(p_json,'[]'), '$[*]' COLUMNS (
         hoc_vien_id INT         PATH '$.hocVienId',
         trang_thai  VARCHAR(10) PATH '$.trangThai',
         ghi_chu     VARCHAR(300) PATH '$.ghiChu'
       )) jt
  WHERE jt.hoc_vien_id IS NOT NULL
  ON DUPLICATE KEY UPDATE
    trang_thai = VALUES(trang_thai), ngay = VALUES(ngay), ghi_chu = VALUES(ghi_chu);
  SET v_so = (SELECT JSON_LENGTH(COALESCE(p_json,'[]')));
  SELECT v_so AS so_ban_ghi, p_lop_hoc_id AS lop_hoc_id, p_buoi_so AS buoi_so;
END $$

DROP PROCEDURE IF EXISTS sp_diemdanh_theo_buoi $$
CREATE PROCEDURE sp_diemdanh_theo_buoi(IN p_lop_hoc_id INT, IN p_buoi_so INT)
BEGIN
  SELECT dd.id, dd.hoc_vien_id, hv.ho_ten, dd.buoi_so, dd.ngay, dd.trang_thai, dd.ghi_chu
  FROM diem_danh dd JOIN hoc_vien hv ON hv.id = dd.hoc_vien_id
  WHERE dd.lop_hoc_id = p_lop_hoc_id AND dd.buoi_so = p_buoi_so
  ORDER BY hv.ho_ten;
END $$

DROP PROCEDURE IF EXISTS sp_diemdanh_thongke_hocvien $$
CREATE PROCEDURE sp_diemdanh_thongke_hocvien(IN p_hoc_vien_id INT, IN p_lop_id INT)
BEGIN
  SELECT p_hoc_vien_id AS hoc_vien_id, p_lop_id AS lop_hoc_id,
         COUNT(*) AS tong_buoi,
         SUM(trang_thai = 'CO_MAT') AS so_co_mat,
         SUM(trang_thai = 'VANG')   AS so_vang,
         SUM(trang_thai = 'TRE')    AS so_tre,
         ROUND(IF(COUNT(*)=0, 0, SUM(trang_thai IN ('CO_MAT','TRE')) * 100.0 / COUNT(*)), 2) AS ty_le_chuyen_can
  FROM diem_danh
  WHERE hoc_vien_id = p_hoc_vien_id AND lop_hoc_id = p_lop_id;
END $$

-- ============================ ĐT9: ĐIỂM THI ============================
DROP PROCEDURE IF EXISTS sp_diemthi_nhap $$
CREATE PROCEDURE sp_diemthi_nhap(IN p_dang_ky_id INT, IN p_diem_gk DECIMAL(4,2), IN p_diem_ck DECIMAL(4,2))
BEGIN
  DECLARE v_tk DECIMAL(4,2); DECLARE v_xl VARCHAR(20);
  IF NOT EXISTS (SELECT 1 FROM dang_ky WHERE id = p_dang_ky_id AND trang_thai <> 'HUY') THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_KHONG_TON_TAI: Đăng ký không tồn tại hoặc đã huỷ';
  END IF;
  IF p_diem_gk < 0 OR p_diem_gk > 10 OR p_diem_ck < 0 OR p_diem_ck > 10 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_DIEM_BIEN: Điểm phải nằm trong khoảng 0..10';
  END IF;
  SET v_tk = ROUND(p_diem_gk * 0.4 + p_diem_ck * 0.6, 2);
  SET v_xl = CASE
    WHEN v_tk >= 8   THEN 'Giỏi'
    WHEN v_tk >= 6.5 THEN 'Khá'
    WHEN v_tk >= 5   THEN 'Trung bình'
    ELSE 'Yếu' END;
  INSERT INTO diem_thi (dang_ky_id, diem_gk, diem_ck, diem_tk, xep_loai)
  VALUES (p_dang_ky_id, p_diem_gk, p_diem_ck, v_tk, v_xl)
  ON DUPLICATE KEY UPDATE diem_gk = VALUES(diem_gk), diem_ck = VALUES(diem_ck),
    diem_tk = VALUES(diem_tk), xep_loai = VALUES(xep_loai);
  SELECT p_dang_ky_id AS dang_ky_id, v_tk AS diem_tk, v_xl AS xep_loai;
END $$

DROP PROCEDURE IF EXISTS sp_diemthi_bang_diem_lop $$
CREATE PROCEDURE sp_diemthi_bang_diem_lop(IN p_lop_id INT)
BEGIN
  SELECT dk.id AS dang_ky_id, hv.id AS hoc_vien_id, hv.ho_ten,
         dt.diem_gk, dt.diem_ck, dt.diem_tk, dt.xep_loai
  FROM dang_ky dk
  JOIN hoc_vien hv ON hv.id = dk.hoc_vien_id
  LEFT JOIN diem_thi dt ON dt.dang_ky_id = dk.id
  WHERE dk.lop_hoc_id = p_lop_id AND dk.trang_thai <> 'HUY'
  ORDER BY hv.ho_ten;
END $$

-- ============================ ĐT10: CHỨNG CHỈ ============================
DROP PROCEDURE IF EXISTS sp_chungchi_kiem_tra_dieu_kien $$
CREATE PROCEDURE sp_chungchi_kiem_tra_dieu_kien(IN p_dang_ky_id INT)
BEGIN
  DECLARE v_hoc_vien_id INT; DECLARE v_lop_hoc_id INT; DECLARE v_so_buoi INT;
  DECLARE v_diem_tk DECIMAL(4,2); DECLARE v_so_vang INT; DECLARE v_ty_le_vang DECIMAL(5,2);
  DECLARE v_dat_diem TINYINT DEFAULT 0; DECLARE v_dat_cc TINYINT DEFAULT 0;
  DECLARE v_ly_do VARCHAR(300) DEFAULT '';
  SELECT hoc_vien_id, lop_hoc_id INTO v_hoc_vien_id, v_lop_hoc_id FROM dang_ky WHERE id = p_dang_ky_id;
  IF v_hoc_vien_id IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_KHONG_TON_TAI: Đăng ký không tồn tại';
  END IF;
  SELECT kh.so_buoi INTO v_so_buoi FROM lop_hoc lh JOIN khoa_hoc kh ON kh.id = lh.khoa_hoc_id WHERE lh.id = v_lop_hoc_id;
  SELECT diem_tk INTO v_diem_tk FROM diem_thi WHERE dang_ky_id = p_dang_ky_id;
  SELECT COUNT(*) INTO v_so_vang FROM diem_danh WHERE lop_hoc_id = v_lop_hoc_id AND hoc_vien_id = v_hoc_vien_id AND trang_thai = 'VANG';
  SET v_ty_le_vang = IF(COALESCE(v_so_buoi,0) = 0, 0, v_so_vang * 100.0 / v_so_buoi);
  SET v_dat_diem = (v_diem_tk IS NOT NULL AND v_diem_tk >= 5);
  SET v_dat_cc = (v_ty_le_vang <= 20);
  IF v_dat_diem = 0 THEN SET v_ly_do = CONCAT(v_ly_do, 'Chưa đạt điểm tổng kết (>=5). '); END IF;
  IF v_dat_cc = 0 THEN SET v_ly_do = CONCAT(v_ly_do, 'Tỷ lệ vắng vượt 20%. '); END IF;
  SELECT (v_dat_diem = 1 AND v_dat_cc = 1) AS du_dieu_kien,
         v_diem_tk AS diem_tk, v_so_vang AS so_buoi_vang, v_so_buoi AS tong_so_buoi, v_ty_le_vang AS ty_le_vang,
         IF(v_dat_diem = 1 AND v_dat_cc = 1, 'Đủ điều kiện cấp chứng chỉ', TRIM(v_ly_do)) AS ly_do;
END $$

DROP PROCEDURE IF EXISTS sp_chungchi_cap $$
CREATE PROCEDURE sp_chungchi_cap(IN p_dang_ky_id INT, IN p_file_base64 LONGTEXT, IN p_nguoi_ky VARCHAR(100), OUT p_ma_cc VARCHAR(50))
BEGIN
  DECLARE v_hoc_vien_id INT; DECLARE v_lop_hoc_id INT; DECLARE v_so_buoi INT;
  DECLARE v_diem_tk DECIMAL(4,2); DECLARE v_so_vang INT; DECLARE v_ty_le_vang DECIMAL(5,2);
  DECLARE v_xep_loai VARCHAR(20);
  DECLARE EXIT HANDLER FOR SQLEXCEPTION BEGIN ROLLBACK; RESIGNAL; END;
  START TRANSACTION;
    SELECT hoc_vien_id, lop_hoc_id INTO v_hoc_vien_id, v_lop_hoc_id FROM dang_ky WHERE id = p_dang_ky_id FOR UPDATE;
    IF v_hoc_vien_id IS NULL THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_KHONG_TON_TAI: Đăng ký không tồn tại';
    END IF;
    IF EXISTS (SELECT 1 FROM chung_chi WHERE dang_ky_id = p_dang_ky_id) THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_DA_CAP: Đăng ký này đã được cấp chứng chỉ';
    END IF;
    SELECT kh.so_buoi INTO v_so_buoi FROM lop_hoc lh JOIN khoa_hoc kh ON kh.id = lh.khoa_hoc_id WHERE lh.id = v_lop_hoc_id;
    SELECT diem_tk, xep_loai INTO v_diem_tk, v_xep_loai FROM diem_thi WHERE dang_ky_id = p_dang_ky_id;
    SELECT COUNT(*) INTO v_so_vang FROM diem_danh WHERE lop_hoc_id = v_lop_hoc_id AND hoc_vien_id = v_hoc_vien_id AND trang_thai = 'VANG';
    SET v_ty_le_vang = IF(COALESCE(v_so_buoi,0) = 0, 0, v_so_vang * 100.0 / v_so_buoi);
    IF v_diem_tk IS NULL OR v_diem_tk < 5 THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_CHUA_DU_DIEU_KIEN: Chưa đạt điểm tổng kết để cấp chứng chỉ';
    END IF;
    IF v_ty_le_vang > 20 THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'TMS_CHUA_DU_DIEU_KIEN: Tỷ lệ vắng vượt 20%, không đủ điều kiện';
    END IF;
    SET p_ma_cc = CONCAT('CC', DATE_FORMAT(NOW(), '%Y%m%d'), LPAD(p_dang_ky_id, 5, '0'));
    INSERT INTO chung_chi (ma_cc, dang_ky_id, ngay_cap, xep_loai, file_pdf, nguoi_ky)
    VALUES (p_ma_cc, p_dang_ky_id, CURDATE(), v_xep_loai,
            IF(p_file_base64 IS NULL OR p_file_base64 = '', NULL, FROM_BASE64(p_file_base64)), p_nguoi_ky);
    UPDATE dang_ky SET trang_thai = 'HOAN_THANH' WHERE id = p_dang_ky_id;
  COMMIT;
  SELECT p_ma_cc AS ma_cc, LAST_INSERT_ID() AS id;
END $$

DROP PROCEDURE IF EXISTS sp_chungchi_get $$
CREATE PROCEDURE sp_chungchi_get(IN p_id INT)
BEGIN
  SELECT cc.id, cc.ma_cc, cc.dang_ky_id, cc.ngay_cap, cc.xep_loai, cc.nguoi_ky,
         hv.ho_ten AS hoc_vien_ten, lh.ma_lop
  FROM chung_chi cc
  JOIN dang_ky dk ON dk.id = cc.dang_ky_id
  JOIN hoc_vien hv ON hv.id = dk.hoc_vien_id
  JOIN lop_hoc lh ON lh.id = dk.lop_hoc_id
  WHERE cc.id = p_id;
END $$

DROP PROCEDURE IF EXISTS sp_chungchi_download $$
CREATE PROCEDURE sp_chungchi_download(IN p_id INT)
BEGIN
  SELECT ma_cc, file_pdf FROM chung_chi WHERE id = p_id;
END $$

DROP PROCEDURE IF EXISTS sp_chungchi_search $$
CREATE PROCEDURE sp_chungchi_search(IN p_ma_cc VARCHAR(50), IN p_dang_ky_id INT, IN p_xep_loai VARCHAR(20),
    IN p_page INT, IN p_size INT, OUT p_total BIGINT)
BEGIN
  DECLARE v_offset INT;
  IF p_page IS NULL OR p_page < 1 THEN SET p_page = 1; END IF;
  IF p_size IS NULL OR p_size < 1 THEN SET p_size = 20; END IF;
  SET v_offset = (p_page - 1) * p_size;

  SELECT COUNT(*) INTO p_total
  FROM chung_chi cc
  WHERE (p_ma_cc IS NULL OR p_ma_cc = '' OR cc.ma_cc LIKE CONCAT('%', p_ma_cc, '%'))
    AND (p_dang_ky_id IS NULL OR cc.dang_ky_id = p_dang_ky_id)
    AND (p_xep_loai IS NULL OR p_xep_loai = '' OR cc.xep_loai = p_xep_loai);

  SELECT cc.id, cc.ma_cc, cc.dang_ky_id, cc.ngay_cap, cc.xep_loai, cc.nguoi_ky,
         hv.ho_ten AS hoc_vien_ten, lh.ma_lop
  FROM chung_chi cc
  JOIN dang_ky dk ON dk.id = cc.dang_ky_id
  JOIN hoc_vien hv ON hv.id = dk.hoc_vien_id
  JOIN lop_hoc lh ON lh.id = dk.lop_hoc_id
  WHERE (p_ma_cc IS NULL OR p_ma_cc = '' OR cc.ma_cc LIKE CONCAT('%', p_ma_cc, '%'))
    AND (p_dang_ky_id IS NULL OR cc.dang_ky_id = p_dang_ky_id)
    AND (p_xep_loai IS NULL OR p_xep_loai = '' OR cc.xep_loai = p_xep_loai)
  ORDER BY cc.id DESC
  LIMIT v_offset, p_size;
END $$

DELIMITER ;
