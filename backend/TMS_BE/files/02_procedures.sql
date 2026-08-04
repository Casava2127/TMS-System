-- =====================================================================
-- 02_procedures.sql  —  Stored Procedures cho hệ thống TMS
-- Chạy:  mysql -u tms_user -p tms_db < 02_procedures.sql
--
-- LƯU Ý về DELIMITER:
--   Bình thường MySQL kết thúc lệnh bằng dấu ;
--   Nhưng trong SP có nhiều dấu ; ở giữa, nên ta đổi tạm delimiter
--   thành $$ để MySQL biết SP kết thúc ở đâu, rồi trả về ; sau cùng.
-- =====================================================================

USE tms_db;

-- ##############################################################
-- ĐỐI TƯỢNG 1 — DanhMuc: CRUD + chống trùng + chặn xoá (SIGNAL)
-- ##############################################################

DROP PROCEDURE IF EXISTS sp_danhmuc_list_by_loai;
DELIMITER $$
CREATE PROCEDURE sp_danhmuc_list_by_loai(IN p_loai_dm VARCHAR(50))
BEGIN
    SELECT id, loai_dm, ma, ten, thu_tu, trang_thai
    FROM danh_muc
    WHERE loai_dm = p_loai_dm AND trang_thai = 1
    ORDER BY thu_tu, id;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_danhmuc_get;
DELIMITER $$
CREATE PROCEDURE sp_danhmuc_get(IN p_id INT)
BEGIN
    SELECT id, loai_dm, ma, ten, thu_tu, trang_thai
    FROM danh_muc WHERE id = p_id;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_danhmuc_create;
DELIMITER $$
CREATE PROCEDURE sp_danhmuc_create(
    IN p_loai_dm VARCHAR(50),
    IN p_ma      VARCHAR(50),
    IN p_ten     VARCHAR(200),
    IN p_thu_tu  INT
)
BEGIN
    -- Chống trùng (loai_dm, ma): nếu đã tồn tại thì báo lỗi tiếng Việt
    IF EXISTS (SELECT 1 FROM danh_muc WHERE loai_dm = p_loai_dm AND ma = p_ma) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Mã danh mục đã tồn tại trong loại này.';
    END IF;

    INSERT INTO danh_muc(loai_dm, ma, ten, thu_tu, trang_thai)
    VALUES (p_loai_dm, p_ma, p_ten, IFNULL(p_thu_tu, 0), 1);

    SELECT LAST_INSERT_ID() AS new_id;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_danhmuc_update;
DELIMITER $$
CREATE PROCEDURE sp_danhmuc_update(
    IN p_id     INT,
    IN p_ma     VARCHAR(50),
    IN p_ten    VARCHAR(200),
    IN p_thu_tu INT
)
BEGIN
    UPDATE danh_muc
    SET ma = p_ma, ten = p_ten, thu_tu = IFNULL(p_thu_tu, thu_tu)
    WHERE id = p_id;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_danhmuc_delete;
DELIMITER $$
CREATE PROCEDURE sp_danhmuc_delete(IN p_id INT)
BEGIN
    -- Chặn xoá nếu đang được tham chiếu bởi khoa_hoc (trinh_do_id)
    IF EXISTS (SELECT 1 FROM khoa_hoc WHERE trinh_do_id = p_id) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Không thể xoá: danh mục đang được sử dụng.';
    END IF;

    DELETE FROM danh_muc WHERE id = p_id;
END$$
DELIMITER ;


-- ##############################################################
-- ĐỐI TƯỢNG 2 — HocVien: Search + phân trang (LIMIT) + OUT total
-- ##############################################################

DROP PROCEDURE IF EXISTS sp_hocvien_search;
DELIMITER $$
CREATE PROCEDURE sp_hocvien_search(
    IN  p_ho_ten VARCHAR(200),
    IN  p_sdt    VARCHAR(15),
    IN  p_gioi_tinh TINYINT,
    IN  p_page   INT,          -- trang bắt đầu từ 1
    IN  p_size   INT,          -- số dòng mỗi trang
    OUT p_total  BIGINT        -- tổng số bản ghi (cho phân trang)
)
BEGIN
    DECLARE v_offset INT;
    DECLARE v_size   INT;
    SET v_size   = IFNULL(p_size, 10);
    SET v_offset = (IFNULL(p_page, 1) - 1) * v_size;

    -- Đếm tổng số bản ghi khớp điều kiện -> gán vào OUT p_total
    SELECT COUNT(*) INTO p_total
    FROM hoc_vien
    WHERE (p_ho_ten IS NULL OR ho_ten LIKE CONCAT('%', p_ho_ten, '%'))
      AND (p_sdt    IS NULL OR sdt = p_sdt)
      AND (p_gioi_tinh IS NULL OR gioi_tinh = p_gioi_tinh);

    -- Trả về result set 1 trang
    SELECT id, ma_hv, ho_ten, gioi_tinh, ngay_sinh, email, sdt
    FROM hoc_vien
    WHERE (p_ho_ten IS NULL OR ho_ten LIKE CONCAT('%', p_ho_ten, '%'))
      AND (p_sdt    IS NULL OR sdt = p_sdt)
      AND (p_gioi_tinh IS NULL OR gioi_tinh = p_gioi_tinh)
    ORDER BY id DESC
    LIMIT v_offset, v_size;   -- MySQL: LIMIT offset, count (chỉ nhận biến/số, không nhận hàm)
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_hocvien_get;
DELIMITER $$
CREATE PROCEDURE sp_hocvien_get(IN p_id INT)
BEGIN
    SELECT id, ma_hv, ho_ten, gioi_tinh, ngay_sinh, email, sdt,
           dia_chi, xaphuong_id, anh_dai_dien
    FROM hoc_vien WHERE id = p_id;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_hocvien_create;
DELIMITER $$
CREATE PROCEDURE sp_hocvien_create(
    IN p_ho_ten VARCHAR(200),
    IN p_gioi_tinh TINYINT,
    IN p_ngay_sinh DATE,
    IN p_email  VARCHAR(200),
    IN p_sdt    VARCHAR(15),
    IN p_dia_chi VARCHAR(500),
    IN p_nguoi_tao VARCHAR(100),
    OUT p_new_id INT
)
BEGIN
    INSERT INTO hoc_vien(ho_ten, gioi_tinh, ngay_sinh, email, sdt, dia_chi, nguoi_tao)
    VALUES (p_ho_ten, p_gioi_tinh, p_ngay_sinh, p_email, p_sdt, p_dia_chi, p_nguoi_tao);

    SET p_new_id = LAST_INSERT_ID();
    -- Sinh mã HV tự động dạng HV000001
    UPDATE hoc_vien SET ma_hv = CONCAT('HV', LPAD(p_new_id, 6, '0')) WHERE id = p_new_id;
END$$
DELIMITER ;

-- Cascading dropdown 3 cấp
DROP PROCEDURE IF EXISTS sp_diachi_tinh;
DELIMITER $$
CREATE PROCEDURE sp_diachi_tinh()
BEGIN
    SELECT id, ma, ten FROM tinh ORDER BY ten;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_diachi_quanhuyen;
DELIMITER $$
CREATE PROCEDURE sp_diachi_quanhuyen(IN p_tinh_id INT)
BEGIN
    SELECT id, ma, ten FROM quan_huyen WHERE tinh_id = p_tinh_id ORDER BY ten;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_diachi_xaphuong;
DELIMITER $$
CREATE PROCEDURE sp_diachi_xaphuong(IN p_quanhuyen_id INT)
BEGIN
    SELECT id, ma, ten FROM xa_phuong WHERE quan_huyen_id = p_quanhuyen_id ORDER BY ten;
END$$
DELIMITER ;


-- ##############################################################
-- ĐỐI TƯỢNG 3 — GiaoVien: Đổi trạng thái + ràng buộc nghiệp vụ
-- ##############################################################

DROP PROCEDURE IF EXISTS sp_giaovien_list;
DELIMITER $$
CREATE PROCEDURE sp_giaovien_list()
BEGIN
    SELECT id, ma_gv, ho_ten, chuyen_mon, trinh_do, so_nam_kn, trang_thai
    FROM giao_vien ORDER BY id DESC;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_giaovien_doi_trangthai;
DELIMITER $$
CREATE PROCEDURE sp_giaovien_doi_trangthai(
    IN p_id         INT,
    IN p_trang_thai TINYINT,
    IN p_ly_do      VARCHAR(500)
)
BEGIN
    -- Nếu chuyển sang "Nghỉ" (0) mà GV còn lớp Đang học -> báo lỗi
    IF p_trang_thai = 0 THEN
        IF EXISTS (
            SELECT 1 FROM lop_hoc
            WHERE giao_vien_id = p_id AND trang_thai = 'DANG_HOC'
        ) THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Không thể cho nghỉ: giáo viên còn lớp đang dạy.';
        END IF;
    END IF;

    UPDATE giao_vien SET trang_thai = p_trang_thai WHERE id = p_id;
END$$
DELIMITER ;


-- ##############################################################
-- ĐỐI TƯỢNG 4 — KhoaHoc: map Entity (RowMapper), DECIMAL, LONGTEXT
-- ##############################################################

DROP PROCEDURE IF EXISTS sp_khoahoc_list;
DELIMITER $$
CREATE PROCEDURE sp_khoahoc_list()
BEGIN
    SELECT id, ma_kh, ten_kh, trinh_do_id, so_buoi, hoc_phi, mo_ta, trang_thai
    FROM khoa_hoc ORDER BY id DESC;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_khoahoc_create;
DELIMITER $$
CREATE PROCEDURE sp_khoahoc_create(
    IN p_ten_kh   VARCHAR(200),
    IN p_trinh_do_id INT,
    IN p_so_buoi  INT,
    IN p_hoc_phi  DECIMAL(12,0),
    IN p_mo_ta    LONGTEXT,
    OUT p_new_id  INT
)
BEGIN
    INSERT INTO khoa_hoc(ten_kh, trinh_do_id, so_buoi, hoc_phi, mo_ta, trang_thai)
    VALUES (p_ten_kh, p_trinh_do_id, p_so_buoi, p_hoc_phi, p_mo_ta, 1);
    SET p_new_id = LAST_INSERT_ID();
    UPDATE khoa_hoc SET ma_kh = CONCAT('KH', LPAD(p_new_id, 4, '0')) WHERE id = p_new_id;
END$$
DELIMITER ;


-- ##############################################################
-- ĐỐI TƯỢNG 5 — LopHoc: Master-Detail (nhiều result set) + JSON_TABLE
-- ##############################################################

DROP PROCEDURE IF EXISTS sp_lophoc_get_detail;
DELIMITER $$
CREATE PROCEDURE sp_lophoc_get_detail(IN p_id INT)
BEGIN
    -- SELECT 1: thông tin lớp
    SELECT id, ma_lop, khoa_hoc_id, giao_vien_id, phong_hoc_id,
           ngay_khai_giang, si_so_max, si_so, trang_thai
    FROM lop_hoc WHERE id = p_id;

    -- SELECT 2: danh sách lịch (detail)
    SELECT id, lop_hoc_id, thu, ca_hoc_id, phong_id
    FROM lop_hoc_lich WHERE lop_hoc_id = p_id ORDER BY thu;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_lophoc_create;
DELIMITER $$
CREATE PROCEDURE sp_lophoc_create(
    IN p_khoa_hoc_id  INT,
    IN p_giao_vien_id INT,
    IN p_ngay_khai_giang DATE,
    IN p_si_so_max    INT,
    IN p_lich_json    LONGTEXT,   -- ví dụ: [{"thu":2,"caHocId":1,"phongId":1}, ...]
    OUT p_new_id      INT
)
BEGIN
    INSERT INTO lop_hoc(khoa_hoc_id, giao_vien_id, ngay_khai_giang, si_so_max, si_so, trang_thai)
    VALUES (p_khoa_hoc_id, p_giao_vien_id, p_ngay_khai_giang, p_si_so_max, 0, 'CHUA_HOC');
    SET p_new_id = LAST_INSERT_ID();
    UPDATE lop_hoc SET ma_lop = CONCAT('LOP', LPAD(p_new_id, 4, '0')) WHERE id = p_new_id;

    -- Parse mảng JSON lịch bằng JSON_TABLE rồi insert nhiều dòng trong 1 lần
    IF p_lich_json IS NOT NULL AND JSON_VALID(p_lich_json) THEN
        INSERT INTO lop_hoc_lich(lop_hoc_id, thu, ca_hoc_id, phong_id)
        SELECT p_new_id, jt.thu, jt.caHocId, jt.phongId
        FROM JSON_TABLE(p_lich_json, '$[*]'
            COLUMNS (
                thu     INT PATH '$.thu',
                caHocId INT PATH '$.caHocId',
                phongId INT PATH '$.phongId'
            )
        ) AS jt;
    END IF;
END$$
DELIMITER ;


-- ##############################################################
-- ĐỐI TƯỢNG 6 — DangKyHoc: Transaction đa bảng, rollback
-- ##############################################################

DROP PROCEDURE IF EXISTS sp_dangky_enroll;
DELIMITER $$
CREATE PROCEDURE sp_dangky_enroll(
    IN  p_hoc_vien_id INT,
    IN  p_lop_hoc_id  INT,
    OUT p_dang_ky_id  INT,
    OUT p_hoc_phi_id  INT
)
proc: BEGIN
    DECLARE v_si_so     INT;
    DECLARE v_si_so_max INT;
    DECLARE v_hoc_phi   DECIMAL(12,0);

    -- Handler: gặp lỗi bất kỳ -> rollback rồi ném lại lỗi
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    -- Kiểm tra sĩ số
    SELECT si_so, si_so_max INTO v_si_so, v_si_so_max
    FROM lop_hoc WHERE id = p_lop_hoc_id FOR UPDATE;

    IF v_si_so >= v_si_so_max THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Lớp đã đủ sĩ số.';
    END IF;

    -- Kiểm tra trùng đăng ký (UNIQUE key cũng chặn, nhưng báo lỗi rõ ràng hơn)
    IF EXISTS (SELECT 1 FROM dang_ky
               WHERE hoc_vien_id = p_hoc_vien_id AND lop_hoc_id = p_lop_hoc_id
                 AND trang_thai = 'DA_DK') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Học viên đã đăng ký lớp này.';
    END IF;

    -- INSERT đăng ký
    INSERT INTO dang_ky(hoc_vien_id, lop_hoc_id, trang_thai)
    VALUES (p_hoc_vien_id, p_lop_hoc_id, 'DA_DK');
    SET p_dang_ky_id = LAST_INSERT_ID();

    -- Lấy học phí từ khóa học của lớp
    SELECT kh.hoc_phi INTO v_hoc_phi
    FROM lop_hoc lh JOIN khoa_hoc kh ON lh.khoa_hoc_id = kh.id
    WHERE lh.id = p_lop_hoc_id;

    -- Sinh công nợ học phí
    INSERT INTO hoc_phi(dang_ky_id, so_tien_phai_thu, so_tien_da_thu, trang_thai)
    VALUES (p_dang_ky_id, IFNULL(v_hoc_phi,0), 0, 'CHUA_THU');
    SET p_hoc_phi_id = LAST_INSERT_ID();

    -- Tăng sĩ số
    UPDATE lop_hoc SET si_so = si_so + 1 WHERE id = p_lop_hoc_id;

    COMMIT;
END$$
DELIMITER ;


-- ##############################################################
-- ĐỐI TƯỢNG 7 — HocPhi: thanh toán từng phần + báo cáo SUM/GROUP BY
-- ##############################################################

DROP PROCEDURE IF EXISTS sp_hocphi_thanh_toan;
DELIMITER $$
CREATE PROCEDURE sp_hocphi_thanh_toan(
    IN p_hoc_phi_id INT,
    IN p_so_tien    DECIMAL(12,0),
    IN p_hinh_thuc_tt_id INT,
    IN p_nguoi_thu  VARCHAR(100)
)
BEGIN
    DECLARE v_phai_thu DECIMAL(12,0);
    DECLARE v_da_thu   DECIMAL(12,0);

    SELECT so_tien_phai_thu, so_tien_da_thu INTO v_phai_thu, v_da_thu
    FROM hoc_phi WHERE id = p_hoc_phi_id;

    -- Chặn thu vượt số phải thu
    IF (v_da_thu + p_so_tien) > v_phai_thu THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Số tiền thu vượt quá công nợ.';
    END IF;

    -- Ghi phiếu thu
    INSERT INTO phieu_thu(hoc_phi_id, so_tien, hinh_thuc_tt_id, nguoi_thu)
    VALUES (p_hoc_phi_id, p_so_tien, p_hinh_thuc_tt_id, p_nguoi_thu);

    -- Cộng dồn + cập nhật trạng thái
    SET v_da_thu = v_da_thu + p_so_tien;
    UPDATE hoc_phi
    SET so_tien_da_thu = v_da_thu,
        trang_thai = CASE
            WHEN v_da_thu = 0 THEN 'CHUA_THU'
            WHEN v_da_thu < v_phai_thu THEN 'THU_MOT_PHAN'
            ELSE 'DA_THU_DU'
        END
    WHERE id = p_hoc_phi_id;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_doanhthu_thongke;
DELIMITER $$
CREATE PROCEDURE sp_doanhthu_thongke(
    IN p_tu_ngay DATE,
    IN p_den_ngay DATE
)
BEGIN
    -- Tổng doanh thu theo tháng
    SELECT DATE_FORMAT(pt.ngay_thu, '%Y-%m') AS thang,
           SUM(pt.so_tien) AS tong_thu,
           COUNT(*) AS so_phieu
    FROM phieu_thu pt
    WHERE (p_tu_ngay IS NULL OR pt.ngay_thu >= p_tu_ngay)
      AND (p_den_ngay IS NULL OR pt.ngay_thu <= p_den_ngay)
    GROUP BY DATE_FORMAT(pt.ngay_thu, '%Y-%m')
    ORDER BY thang;
END$$
DELIMITER ;


-- ##############################################################
-- ĐỐI TƯỢNG 8 — DiemDanh: batch upsert bằng JSON_TABLE
-- ##############################################################

DROP PROCEDURE IF EXISTS sp_diemdanh_batch;
DELIMITER $$
CREATE PROCEDURE sp_diemdanh_batch(
    IN p_lop_hoc_id INT,
    IN p_buoi_so    INT,
    IN p_ngay       DATE,
    IN p_json       LONGTEXT   -- [{"hocVienId":1,"trangThai":"CO_MAT","ghiChu":""}, ...]
)
BEGIN
    IF NOT JSON_VALID(p_json) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Dữ liệu điểm danh không hợp lệ.';
    END IF;

    -- INSERT ... ON DUPLICATE KEY UPDATE = upsert (ghi mới hoặc ghi đè)
    INSERT INTO diem_danh(lop_hoc_id, buoi_so, hoc_vien_id, ngay, trang_thai, ghi_chu)
    SELECT p_lop_hoc_id, p_buoi_so, jt.hocVienId, p_ngay, jt.trangThai, jt.ghiChu
    FROM JSON_TABLE(p_json, '$[*]'
        COLUMNS (
            hocVienId INT PATH '$.hocVienId',
            trangThai VARCHAR(10) PATH '$.trangThai',
            ghiChu    VARCHAR(500) PATH '$.ghiChu'
        )
    ) AS jt
    ON DUPLICATE KEY UPDATE
        trang_thai = VALUES(trang_thai),
        ghi_chu    = VALUES(ghi_chu),
        ngay       = VALUES(ngay);
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_diemdanh_thongke_hocvien;
DELIMITER $$
CREATE PROCEDURE sp_diemdanh_thongke_hocvien(
    IN p_hoc_vien_id INT,
    IN p_lop_id INT
)
BEGIN
    SELECT
        COUNT(*) AS tong_buoi,
        SUM(trang_thai = 'CO_MAT') AS so_co_mat,
        SUM(trang_thai = 'VANG')   AS so_vang,
        ROUND(SUM(trang_thai = 'CO_MAT') / COUNT(*) * 100, 1) AS ty_le_chuyen_can
    FROM diem_danh
    WHERE hoc_vien_id = p_hoc_vien_id AND lop_hoc_id = p_lop_id;
END$$
DELIMITER ;


-- ##############################################################
-- ĐỐI TƯỢNG 9 — DiemThi: tính điểm TK + xếp loại bằng CASE
-- ##############################################################

DROP PROCEDURE IF EXISTS sp_diemthi_nhap;
DELIMITER $$
CREATE PROCEDURE sp_diemthi_nhap(
    IN p_dang_ky_id INT,
    IN p_diem_gk    DECIMAL(4,2),
    IN p_diem_ck    DECIMAL(4,2)
)
BEGIN
    DECLARE v_tk       DECIMAL(4,2);
    DECLARE v_xep_loai VARCHAR(20);

    -- Validate miền giá trị 0..10 (validate lần 2 sau DTO)
    IF p_diem_gk < 0 OR p_diem_gk > 10 OR p_diem_ck < 0 OR p_diem_ck > 10 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Điểm phải nằm trong khoảng 0 đến 10.';
    END IF;

    SET v_tk = p_diem_gk * 0.4 + p_diem_ck * 0.6;

    SET v_xep_loai = CASE
        WHEN v_tk >= 8.0 THEN 'Giỏi'
        WHEN v_tk >= 6.5 THEN 'Khá'
        WHEN v_tk >= 5.0 THEN 'Trung bình'
        ELSE 'Yếu'
    END;

    -- upsert điểm thi (dang_ky_id là UNIQUE)
    INSERT INTO diem_thi(dang_ky_id, diem_gk, diem_ck, diem_tk, xep_loai)
    VALUES (p_dang_ky_id, p_diem_gk, p_diem_ck, v_tk, v_xep_loai)
    ON DUPLICATE KEY UPDATE
        diem_gk = p_diem_gk, diem_ck = p_diem_ck,
        diem_tk = v_tk, xep_loai = v_xep_loai;

    SELECT v_tk AS diem_tk, v_xep_loai AS xep_loai;
END$$
DELIMITER ;


-- ##############################################################
-- ĐỐI TƯỢNG 10 — ChungChi: kiểm tra điều kiện + cấp + file nhị phân
-- ##############################################################

DROP PROCEDURE IF EXISTS sp_chungchi_kiem_tra_dieu_kien;
DELIMITER $$
CREATE PROCEDURE sp_chungchi_kiem_tra_dieu_kien(IN p_dang_ky_id INT)
BEGIN
    DECLARE v_diem_tk DECIMAL(4,2);
    DECLARE v_ty_le   DECIMAL(5,1);
    DECLARE v_pass    TINYINT DEFAULT 1;
    DECLARE v_ly_do   VARCHAR(500) DEFAULT '';
    DECLARE v_lop_id  INT;
    DECLARE v_hv_id   INT;

    SELECT lop_hoc_id, hoc_vien_id INTO v_lop_id, v_hv_id
    FROM dang_ky WHERE id = p_dang_ky_id;

    -- Điều kiện 1: điểm tổng kết >= 5
    SELECT diem_tk INTO v_diem_tk FROM diem_thi WHERE dang_ky_id = p_dang_ky_id;
    IF v_diem_tk IS NULL OR v_diem_tk < 5.0 THEN
        SET v_pass = 0;
        SET v_ly_do = CONCAT(v_ly_do, 'Điểm tổng kết chưa đạt. ');
    END IF;

    -- Điều kiện 2: chuyên cần >= 80%
    SELECT ROUND(SUM(trang_thai='CO_MAT')/COUNT(*)*100,1) INTO v_ty_le
    FROM diem_danh WHERE hoc_vien_id = v_hv_id AND lop_hoc_id = v_lop_id;
    IF v_ty_le IS NULL OR v_ty_le < 80 THEN
        SET v_pass = 0;
        SET v_ly_do = CONCAT(v_ly_do, 'Chuyên cần chưa đủ 80%. ');
    END IF;

    SELECT v_pass AS pass,
           IF(v_pass = 1, 'Đủ điều kiện cấp chứng chỉ', v_ly_do) AS ly_do,
           v_diem_tk AS diem_tk, v_ty_le AS ty_le_chuyen_can;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS sp_chungchi_cap;
DELIMITER $$
CREATE PROCEDURE sp_chungchi_cap(
    IN  p_dang_ky_id INT,
    IN  p_file_base64 LONGTEXT,
    IN  p_nguoi_ky   VARCHAR(100),
    OUT p_ma_cc      VARCHAR(30)
)
BEGIN
    DECLARE v_xep_loai VARCHAR(20);
    DECLARE v_new_id   INT;

    -- Chặn cấp trùng
    IF EXISTS (SELECT 1 FROM chung_chi WHERE dang_ky_id = p_dang_ky_id) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Chứng chỉ đã được cấp trước đó.';
    END IF;

    SELECT xep_loai INTO v_xep_loai FROM diem_thi WHERE dang_ky_id = p_dang_ky_id;

    INSERT INTO chung_chi(dang_ky_id, ngay_cap, xep_loai, file_pdf, nguoi_ky)
    VALUES (p_dang_ky_id, CURDATE(), v_xep_loai, FROM_BASE64(p_file_base64), p_nguoi_ky);

    SET v_new_id = LAST_INSERT_ID();
    SET p_ma_cc = CONCAT('CC', DATE_FORMAT(CURDATE(), '%Y'), LPAD(v_new_id, 5, '0'));
    UPDATE chung_chi SET ma_cc = p_ma_cc WHERE id = v_new_id;
END$$
DELIMITER ;

SELECT 'Đã tạo xong toàn bộ stored procedures cho TMS' AS ket_qua;
