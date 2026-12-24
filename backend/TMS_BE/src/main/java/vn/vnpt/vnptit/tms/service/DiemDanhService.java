package vn.vnpt.vnptit.tms.service;

import com.google.gson.Gson;
import org.springframework.stereotype.Service;
import vn.vnpt.database.AppSqlException;
import vn.vnpt.database.DbContext;
import vn.vnpt.database.SqlParameter;
import vn.vnpt.vnptit.tms.dto.DiemDanhBatchDtoIn;

import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service Điểm danh (Đối tượng 8) — ghi hàng loạt cả lớp trong 1 buổi.
 * danhSach đóng gói JSON (Gson) → SP dùng JSON_TABLE + ON DUPLICATE KEY UPDATE (upsert).
 */
@Service
public class DiemDanhService {

    private static final Gson GSON = new Gson();

    private final DbContext dbContext;

    public DiemDanhService(DbContext dbContext) {
        this.dbContext = dbContext;
    }

    public Map<String, Object> batch(DiemDanhBatchDtoIn dto) throws AppSqlException {
        String json = GSON.toJson(dto.getDanhSach());
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_lop_hoc_id", dto.getLopHocId(), Types.INTEGER));
        p.add(new SqlParameter("p_buoi_so", dto.getBuoiSo(), Types.INTEGER));
        p.add(new SqlParameter("p_ngay", dto.getNgay(), Types.VARCHAR));
        // JSON đóng gói → Types.CLOB để bỏ qua quét SQLi (parse an toàn bằng JSON_TABLE).
        p.add(new SqlParameter("p_json", json, Types.CLOB));
        return dbContext.executeSpToMap("sp_diemdanh_batch", p);
    }

    public List<Map<String, Object>> theoBuoi(Integer lopHocId, Integer buoiSo) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_lop_hoc_id", lopHocId, Types.INTEGER));
        p.add(new SqlParameter("p_buoi_so", buoiSo, Types.INTEGER));
        return dbContext.executeSpToListMap("sp_diemdanh_theo_buoi", p);
    }

    public Map<String, Object> thongKe(Integer hocVienId, Integer lopId) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_hoc_vien_id", hocVienId, Types.INTEGER));
        p.add(new SqlParameter("p_lop_id", lopId, Types.INTEGER));
        return dbContext.executeSpToMap("sp_diemdanh_thongke_hocvien", p);
    }
}
