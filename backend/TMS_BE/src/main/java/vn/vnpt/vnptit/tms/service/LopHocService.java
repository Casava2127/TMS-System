package vn.vnpt.vnptit.tms.service;

import com.google.gson.Gson;
import org.springframework.stereotype.Service;
import vn.vnpt.database.AppSqlException;
import vn.vnpt.database.DbContext;
import vn.vnpt.database.SqlParameter;
import vn.vnpt.message.PageResult;
import vn.vnpt.vnptit.tms.dto.LopHocDtoIn;
import vn.vnpt.vnptit.tms.dto.LopHocSearchDto;

import java.sql.Types;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service Lớp học (Đối tượng 5) — master-detail nhiều result set (lớp + lịch học) và lưu lịch
 * qua JSON_TABLE. lichHoc đóng gói JSON bằng Gson.
 */
@Service
public class LopHocService {

    private static final Gson GSON = new Gson();

    private final DbContext dbContext;

    public LopHocService(DbContext dbContext) {
        this.dbContext = dbContext;
    }

    public Map<String, Object> search(LopHocSearchDto dto) throws AppSqlException {
        SqlParameter total = new SqlParameter("p_total", Types.BIGINT);
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_ma_lop", dto.getMaLop(), Types.VARCHAR));
        p.add(new SqlParameter("p_khoa_hoc_id", dto.getKhoaHocId(), Types.INTEGER));
        p.add(new SqlParameter("p_giao_vien_id", dto.getGiaoVienId(), Types.INTEGER));
        p.add(new SqlParameter("p_trang_thai", dto.getTrangThai() == null ? null : String.valueOf(dto.getTrangThai()), Types.VARCHAR));
        p.add(new SqlParameter("p_page", dto.getPageNumber(), Types.INTEGER));
        p.add(new SqlParameter("p_size", dto.getPageSize(), Types.INTEGER));
        p.add(total);
        List<Map<String, Object>> items = dbContext.executeSpToListMap("sp_lophoc_list", p);
        return PageResult.of(items, total.getOutValue(), dto.getPageNumber(), dto.getPageSize());
    }

    /** Lấy chi tiết lớp: SP trả 2 result set → gói {@code { lop, lichHoc }}. */
    public Map<String, Object> getDetail(Integer id) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_id", id, Types.INTEGER));
        Map<String, List<Map<String, Object>>> multi = dbContext.executeSpMultiResult("sp_lophoc_get_detail", p);
        List<Map<String, Object>> lop = multi.getOrDefault("items_1", Collections.emptyList());
        List<Map<String, Object>> lich = multi.getOrDefault("items_2", Collections.emptyList());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("lop", lop.isEmpty() ? null : lop.get(0));
        result.put("lichHoc", lich);
        return result;
    }

    public Map<String, Object> create(LopHocDtoIn dto) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_ma_lop", dto.getMaLop(), Types.VARCHAR));
        p.add(new SqlParameter("p_khoa_hoc_id", dto.getKhoaHocId(), Types.INTEGER));
        p.add(new SqlParameter("p_giao_vien_id", dto.getGiaoVienId(), Types.INTEGER));
        p.add(new SqlParameter("p_phong_hoc_id", dto.getPhongHocId(), Types.INTEGER));
        p.add(new SqlParameter("p_ngay_khai_giang", dto.getNgayKhaiGiang(), Types.VARCHAR));
        p.add(new SqlParameter("p_si_so_max", dto.getSiSoMax(), Types.INTEGER));
        p.add(new SqlParameter("p_lich_json", lichJson(dto), Types.CLOB));
        return dbContext.executeSpToMap("sp_lophoc_create", p);
    }

    public Map<String, Object> update(Integer id, LopHocDtoIn dto) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_id", id, Types.INTEGER));
        p.add(new SqlParameter("p_giao_vien_id", dto.getGiaoVienId(), Types.INTEGER));
        p.add(new SqlParameter("p_phong_hoc_id", dto.getPhongHocId(), Types.INTEGER));
        p.add(new SqlParameter("p_ngay_khai_giang", dto.getNgayKhaiGiang(), Types.VARCHAR));
        p.add(new SqlParameter("p_si_so_max", dto.getSiSoMax(), Types.INTEGER));
        p.add(new SqlParameter("p_trang_thai", null, Types.VARCHAR));
        p.add(new SqlParameter("p_lich_json", lichJson(dto), Types.CLOB));
        return dbContext.executeSpToMap("sp_lophoc_update", p);
    }

    private String lichJson(LopHocDtoIn dto) {
        return GSON.toJson(dto.getLichHoc() == null ? Collections.emptyList() : dto.getLichHoc());
    }
}
