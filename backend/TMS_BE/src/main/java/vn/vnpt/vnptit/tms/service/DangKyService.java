package vn.vnpt.vnptit.tms.service;

import org.springframework.stereotype.Service;
import vn.vnpt.database.AppSqlException;
import vn.vnpt.database.DbContext;
import vn.vnpt.database.SqlParameter;
import vn.vnpt.message.PageResult;
import vn.vnpt.vnptit.tms.dto.DangKyDtoIn;
import vn.vnpt.vnptit.tms.dto.DangKySearchDto;

import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service Đăng ký học (Đối tượng 6) — gọi SP có TRANSACTION đa bảng (ghi đăng ký + sinh học phí +
 * tăng sĩ số, rollback khi lỗi). nguoi_tao lấy từ JWT qua {@link CurrentUser}.
 */
@Service
public class DangKyService {

    private final DbContext dbContext;

    public DangKyService(DbContext dbContext) {
        this.dbContext = dbContext;
    }

    public Map<String, Object> enroll(DangKyDtoIn dto) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_hoc_vien_id", dto.getHocVienId(), Types.INTEGER));
        p.add(new SqlParameter("p_lop_hoc_id", dto.getLopHocId(), Types.INTEGER));
        p.add(new SqlParameter("p_nguoi_tao", CurrentUser.name(), Types.VARCHAR));
        p.add(new SqlParameter("p_dang_ky_id", Types.INTEGER));   // OUT
        p.add(new SqlParameter("p_hoc_phi_id", Types.INTEGER));   // OUT
        return dbContext.executeSpToMap("sp_dangky_enroll", p);
    }

    public Map<String, Object> huy(Integer id) throws AppSqlException {
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_id", id, Types.INTEGER));
        return dbContext.executeSpToMap("sp_dangky_huy", p);
    }

    public Map<String, Object> search(DangKySearchDto dto) throws AppSqlException {
        SqlParameter total = new SqlParameter("p_total", Types.BIGINT);
        List<SqlParameter> p = new ArrayList<>();
        p.add(new SqlParameter("p_hoc_vien_id", dto.getHocVienId(), Types.INTEGER));
        p.add(new SqlParameter("p_lop_hoc_id", dto.getLopHocId(), Types.INTEGER));
        p.add(new SqlParameter("p_trang_thai", dto.getTrangThai(), Types.VARCHAR));
        p.add(new SqlParameter("p_page", dto.getPageNumber(), Types.INTEGER));
        p.add(new SqlParameter("p_size", dto.getPageSize(), Types.INTEGER));
        p.add(total);
        List<Map<String, Object>> items = dbContext.executeSpToListMap("sp_dangky_search", p);
        return PageResult.of(items, total.getOutValue(), dto.getPageNumber(), dto.getPageSize());
    }
}
