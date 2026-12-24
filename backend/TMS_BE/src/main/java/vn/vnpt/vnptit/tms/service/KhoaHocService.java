package vn.vnpt.vnptit.tms.service;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Service;
import vn.vnpt.database.AppSqlException;
import vn.vnpt.database.DbContext;
import vn.vnpt.database.SqlParameter;
import vn.vnpt.vnptit.tms.dto.KhoaHocDtoIn;
import vn.vnpt.vnptit.tms.model.KhoaHocMapper;
import vn.vnpt.vnptit.tms.model.KhoaHocModel;

import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service Khóa học (Đối tượng 4) — minh hoạ "map result set → Entity":
 * {@code executeSpToEntities(..., KhoaHocModel.class)} và {@link KhoaHocMapper} tường minh.
 * {@code moTa} (LONGTEXT) được jsoup sanitize chống XSS trước khi lưu.
 */
@Service
public class KhoaHocService {

    private final DbContext dbContext;

    public KhoaHocService(DbContext dbContext) {
        this.dbContext = dbContext;
    }

    /** DS khóa học → map thẳng result set sang List&lt;KhoaHocModel&gt; (reflection theo tên cột). */
    public List<KhoaHocModel> list(String tenKh, Integer trinhDoId, Integer trangThai) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_ten_kh", tenKh, Types.NVARCHAR));
        p.add(new SqlParameter("p_trinh_do_id", trinhDoId, Types.INTEGER));
        p.add(new SqlParameter("p_trang_thai", trangThai, Types.INTEGER));
        return dbContext.executeSpToEntities("sp_khoahoc_list", p, KhoaHocModel.class);
    }

    /** Chi tiết → đọc Map rồi map tường minh qua {@link KhoaHocMapper#fromMap(Map)}. */
    public KhoaHocModel get(Integer id) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_id", id, Types.INTEGER));
        Map<String, Object> row = dbContext.executeSpToMap("sp_khoahoc_get", p);
        return KhoaHocMapper.fromMap(row);
    }

    public Map<String, Object> create(KhoaHocDtoIn dto) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_ten_kh", dto.getTenKh(), Types.NVARCHAR));
        p.add(new SqlParameter("p_trinh_do_id", dto.getTrinhDoId(), Types.INTEGER));
        p.add(new SqlParameter("p_so_buoi", dto.getSoBuoi(), Types.INTEGER));
        p.add(new SqlParameter("p_hoc_phi", dto.getHocPhi(), Types.DECIMAL));
        // mo_ta là text tự do → jsoup sanitize; dùng Types.CLOB để bỏ qua quét SQLi (đã parameterized).
        p.add(new SqlParameter("p_mo_ta", sanitize(dto.getMoTa()), Types.CLOB));
        return dbContext.executeSpToMap("sp_khoahoc_create", p);
    }

    public Map<String, Object> update(Integer id, KhoaHocDtoIn dto) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_id", id, Types.INTEGER));
        p.add(new SqlParameter("p_ten_kh", dto.getTenKh(), Types.NVARCHAR));
        p.add(new SqlParameter("p_trinh_do_id", dto.getTrinhDoId(), Types.INTEGER));
        p.add(new SqlParameter("p_so_buoi", dto.getSoBuoi(), Types.INTEGER));
        p.add(new SqlParameter("p_hoc_phi", dto.getHocPhi(), Types.DECIMAL));
        p.add(new SqlParameter("p_mo_ta", sanitize(dto.getMoTa()), Types.CLOB));
        return dbContext.executeSpToMap("sp_khoahoc_update", p);
    }

    public Map<String, Object> delete(Integer id) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_id", id, Types.INTEGER));
        return dbContext.executeSpToMap("sp_khoahoc_delete", p);
    }

    /** Làm sạch HTML/XSS cho trường text tự do (jsoup) — A.6.12. */
    private String sanitize(String html) {
        return html == null ? null : Jsoup.clean(html, Safelist.basic());
    }
}
