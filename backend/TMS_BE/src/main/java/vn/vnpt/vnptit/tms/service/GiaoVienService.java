package vn.vnpt.vnptit.tms.service;

import org.springframework.stereotype.Service;
import vn.vnpt.database.AppSqlException;
import vn.vnpt.database.DbContext;
import vn.vnpt.database.SqlParameter;
import vn.vnpt.vnptit.tms.dto.GiaoVienDoiTrangThaiDtoIn;
import vn.vnpt.vnptit.tms.dto.GiaoVienDtoIn;

import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service Giáo viên (Đối tượng 3) — CRUD + đổi trạng thái công tác.
 * Ràng buộc nghiệp vụ (không cho Nghỉ khi còn lớp) nằm trong SP sp_giaovien_doi_trangthai.
 */
@Service
public class GiaoVienService {

    private final DbContext dbContext;

    public GiaoVienService(DbContext dbContext) {
        this.dbContext = dbContext;
    }

    public List<Map<String, Object>> list(String hoTen, Integer trangThai) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_ho_ten", hoTen, Types.NVARCHAR));
        p.add(new SqlParameter("p_trang_thai", trangThai, Types.INTEGER));
        return dbContext.executeSpToListMap("sp_giaovien_list", p);
    }

    public Map<String, Object> get(Integer id) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_id", id, Types.INTEGER));
        return dbContext.executeSpToMap("sp_giaovien_get", p);
    }

    public Map<String, Object> create(GiaoVienDtoIn dto) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_ma_gv", dto.getMaGv(), Types.VARCHAR));
        p.add(new SqlParameter("p_ho_ten", dto.getHoTen(), Types.NVARCHAR));
        p.add(new SqlParameter("p_chuyen_mon", dto.getChuyenMon(), Types.NVARCHAR));
        p.add(new SqlParameter("p_trinh_do_id", dto.getTrinhDoId(), Types.INTEGER));
        p.add(new SqlParameter("p_so_nam_kn", dto.getSoNamKn(), Types.INTEGER));
        p.add(new SqlParameter("p_ngay_vao_lam", dto.getNgayVaoLam(), Types.VARCHAR));
        return dbContext.executeSpToMap("sp_giaovien_create", p);
    }

    public Map<String, Object> update(Integer id, GiaoVienDtoIn dto) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_id", id, Types.INTEGER));
        p.add(new SqlParameter("p_ho_ten", dto.getHoTen(), Types.NVARCHAR));
        p.add(new SqlParameter("p_chuyen_mon", dto.getChuyenMon(), Types.NVARCHAR));
        p.add(new SqlParameter("p_trinh_do_id", dto.getTrinhDoId(), Types.INTEGER));
        p.add(new SqlParameter("p_so_nam_kn", dto.getSoNamKn(), Types.INTEGER));
        p.add(new SqlParameter("p_ngay_vao_lam", dto.getNgayVaoLam(), Types.VARCHAR));
        return dbContext.executeSpToMap("sp_giaovien_update", p);
    }

    public Map<String, Object> doiTrangThai(GiaoVienDoiTrangThaiDtoIn dto) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_id", dto.getId(), Types.INTEGER));
        p.add(new SqlParameter("p_trang_thai", dto.getTrangThai(), Types.INTEGER));
        p.add(new SqlParameter("p_ly_do", dto.getLyDo(), Types.NVARCHAR));
        return dbContext.executeSpToMap("sp_giaovien_doi_trangthai", p);
    }
}
