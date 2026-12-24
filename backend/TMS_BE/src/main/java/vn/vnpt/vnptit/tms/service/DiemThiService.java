package vn.vnpt.vnptit.tms.service;

import org.springframework.stereotype.Service;
import vn.vnpt.database.AppSqlException;
import vn.vnpt.database.DbContext;
import vn.vnpt.database.SqlParameter;
import vn.vnpt.vnptit.tms.dto.DiemThiDtoIn;

import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service Điểm thi (Đối tượng 9) — nhập điểm; tính điểm tổng kết & xếp loại (CASE) nằm trong SP.
 */
@Service
public class DiemThiService {

    private final DbContext dbContext;

    public DiemThiService(DbContext dbContext) {
        this.dbContext = dbContext;
    }

    public Map<String, Object> nhap(DiemThiDtoIn dto) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_dang_ky_id", dto.getDangKyId(), Types.INTEGER));
        p.add(new SqlParameter("p_diem_gk", dto.getDiemGk(), Types.DECIMAL));
        p.add(new SqlParameter("p_diem_ck", dto.getDiemCk(), Types.DECIMAL));
        return dbContext.executeSpToMap("sp_diemthi_nhap", p);
    }

    public List<Map<String, Object>> bangDiemLop(Integer lopId) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_lop_id", lopId, Types.INTEGER));
        return dbContext.executeSpToListMap("sp_diemthi_bang_diem_lop", p);
    }
}
